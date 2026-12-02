package id.ac.ub.preluv.feature.auth

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import android.os.Looper
import androidx.core.content.ContextCompat
import id.ac.ub.preluv.core.model.DistrictOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

data class MalangDistrictDetectionResult(
    val district: DistrictOption,
    val resolvedViaGeocoder: Boolean,
    val outsideMalangArea: Boolean,
    val distanceKm: Double,
    val rawAreaLabel: String? = null,
)

/**
 * Resolves the user's current GPS/network location to one of Kota Malang's 5 kecamatan
 * using Android Geocoder with a Haversine nearest-district coordinate fallback.
 */
object MalangLocationResolver {

    private data class DistrictAnchor(
        val option: DistrictOption,
        val latitude: Double,
        val longitude: Double,
        val keywords: List<String>,
    )

    private val malangAnchors = listOf(
        DistrictAnchor(
            option = DistrictOption.LOWOKWARU,
            latitude = -7.9430,
            longitude = 112.6145,
            keywords = listOf("lowokwaru", "dinoyo", "ketawanggede", "sumbersari", "mojo", "tlogomas", "tunggulwulung", "jatimulyo", "tasikmadu", "tulusrejo", "merjosari", "brawijaya"),
        ),
        DistrictAnchor(
            option = DistrictOption.KLOJEN,
            latitude = -7.9778,
            longitude = 112.6339,
            keywords = listOf("klojen", "kauman", "kiduldalem", "kasin", "sukoharjo", "bareng", "gading kasri", "oro-oro dowo", "rampal celaket", "samaan", "penanggungan"),
        ),
        DistrictAnchor(
            option = DistrictOption.SUKUN,
            latitude = -7.9975,
            longitude = 112.6190,
            keywords = listOf("sukun", "bandungrejosari", "ciptomulyo", "gadang", "kebonsari", "bakalan krajan", "bandulan", "karangbesuki", "pisang candi", "tanjungrejo", "mulyorejo", "dieng"),
        ),
        DistrictAnchor(
            option = DistrictOption.BLIMBING,
            latitude = -7.9415,
            longitude = 112.6465,
            keywords = listOf("blimbing", "arjosari", "balearjosari", "bunulrejo", "jodipan", "kesatrian", "pandanwangi", "polehan", "polowijen", "purwantoro", "purwodadi"),
        ),
        DistrictAnchor(
            option = DistrictOption.KEDUNGKANDANG,
            latitude = -7.9840,
            longitude = 112.6605,
            keywords = listOf("kedungkandang", "sawojajar", "madyopuro", "buring", "arjoyowinangun", "arjowinangun", "bumiayu", "cemoro kandang", "kotalama", "lesanpuro", "mergosono", "tlogowaru", "wonokoyo"),
        ),
    )

    private const val MALANG_RADIUS_KM = 25.0

    fun hasLocationPermission(context: Context): Boolean {
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        return coarse || fine
    }

    suspend fun detectCurrentMalangDistrict(context: Context): Result<MalangDistrictDetectionResult> =
        withContext(Dispatchers.IO) {
            runCatching {
                if (!hasLocationPermission(context)) {
                    throw SecurityException("Izin lokasi belum diaktifkan.")
                }

                val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                    ?: throw IllegalStateException("Layanan lokasi tidak tersedia di perangkat ini.")

                val location = fetchBestLocation(context, locationManager)
                    ?: throw IllegalStateException("Lokasi belum terdeteksi. Pastikan GPS aktif lalu coba lagi.")

                val geocodedText = reverseGeocodeText(context, location.latitude, location.longitude)
                val geocodedMatch = geocodedText?.let { resolveDistrictFromText(it) }
                val (nearest, distanceKm) = nearestMalangDistrictWithDistance(location.latitude, location.longitude)

                if (geocodedMatch != null) {
                    MalangDistrictDetectionResult(
                        district = geocodedMatch,
                        resolvedViaGeocoder = true,
                        outsideMalangArea = false,
                        distanceKm = distanceKm,
                        rawAreaLabel = geocodedText,
                    )
                } else {
                    MalangDistrictDetectionResult(
                        district = nearest,
                        resolvedViaGeocoder = false,
                        outsideMalangArea = distanceKm > MALANG_RADIUS_KM,
                        distanceKm = distanceKm,
                        rawAreaLabel = geocodedText,
                    )
                }
            }
        }

    fun resolveDistrictFromText(rawText: String?): DistrictOption? {
        val normalized = rawText?.lowercase(Locale.ROOT)?.trim().orEmpty()
        if (normalized.isEmpty()) return null
        return malangAnchors.firstOrNull { anchor ->
            anchor.keywords.any { keyword -> normalized.contains(keyword) }
        }?.option
    }

    fun nearestMalangDistrict(latitude: Double, longitude: Double): DistrictOption =
        nearestMalangDistrictWithDistance(latitude, longitude).first

    fun nearestMalangDistrictWithDistance(latitude: Double, longitude: Double): Pair<DistrictOption, Double> {
        var bestAnchor = malangAnchors.first()
        var bestDistance = Double.MAX_VALUE
        for (anchor in malangAnchors) {
            val d = haversineKm(latitude, longitude, anchor.latitude, anchor.longitude)
            if (d < bestDistance) {
                bestDistance = d
                bestAnchor = anchor
            }
        }
        return bestAnchor.option to bestDistance
    }

    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadiusKm * c
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchBestLocation(
        context: Context,
        locationManager: LocationManager,
    ): Location? {
        val candidateProviders = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(LocationManager.FUSED_PROVIDER)
            }
            add(LocationManager.GPS_PROVIDER)
            add(LocationManager.NETWORK_PROVIDER)
            add(LocationManager.PASSIVE_PROVIDER)
        }.filter { provider ->
            runCatching { locationManager.allProviders.contains(provider) }.getOrDefault(false)
        }

        // First try a fresh fix with a bounded timeout so GPS/Network wakes up cleanly.
        val enabledProviders = candidateProviders.filter { provider ->
            provider != LocationManager.PASSIVE_PROVIDER &&
                runCatching { locationManager.isProviderEnabled(provider) }.getOrDefault(false)
        }

        for (provider in enabledProviders) {
            val fresh = requestFreshLocation(context, locationManager, provider)
            if (fresh != null) return fresh
        }

        // Fallback to the freshest cached last-known location across providers.
        return candidateProviders
            .mapNotNull { provider -> runCatching { locationManager.getLastKnownLocation(provider) }.getOrNull() }
            .maxByOrNull { it.time }
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestFreshLocation(
        context: Context,
        locationManager: LocationManager,
        provider: String,
    ): Location? = withTimeoutOrNull(4_500L) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            suspendCancellableCoroutine { cont ->
                val signal = CancellationSignal()
                cont.invokeOnCancellation { signal.cancel() }
                runCatching {
                    locationManager.getCurrentLocation(
                        provider,
                        signal,
                        context.mainExecutor,
                    ) { location ->
                        if (cont.isActive) cont.resume(location)
                    }
                }.onFailure {
                    if (cont.isActive) cont.resume(null)
                }
            }
        } else {
            @Suppress("DEPRECATION")
            suspendCancellableCoroutine { cont ->
                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        locationManager.removeUpdates(this)
                        if (cont.isActive) cont.resume(location)
                    }
                }
                cont.invokeOnCancellation {
                    runCatching { locationManager.removeUpdates(listener) }
                }
                runCatching {
                    locationManager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
                }.onFailure {
                    if (cont.isActive) cont.resume(null)
                }
            }
        }
    }

    private suspend fun reverseGeocodeText(
        context: Context,
        latitude: Double,
        longitude: Double,
    ): String? {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(context, Locale("id", "ID"))
        val addresses: List<Address> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            withTimeoutOrNull(3_000L) {
                suspendCancellableCoroutine { cont ->
                    runCatching {
                        geocoder.getFromLocation(latitude, longitude, 3) { list ->
                            if (cont.isActive) cont.resume(list)
                        }
                    }.onFailure {
                        if (cont.isActive) cont.resume(emptyList())
                    }
                }
            }.orEmpty()
        } else {
            @Suppress("DEPRECATION")
            runCatching { geocoder.getFromLocation(latitude, longitude, 3).orEmpty() }.getOrDefault(emptyList())
        }

        val combined = addresses.firstOrNull()?.let { addr ->
            listOfNotNull(
                addr.subLocality,
                addr.locality,
                addr.subAdminArea,
                addr.getAddressLine(0),
            ).joinToString(", ")
        }
        return combined?.takeIf { it.isNotBlank() }
    }
}
