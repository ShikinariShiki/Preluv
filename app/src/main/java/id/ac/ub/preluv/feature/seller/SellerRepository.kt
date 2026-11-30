
package id.ac.ub.preluv.feature.seller

import id.ac.ub.preluv.core.config.PreLuvSupabaseClient
import id.ac.ub.preluv.core.model.CategoryDto
import id.ac.ub.preluv.core.model.ProductDto
import id.ac.ub.preluv.core.session.AuthSessionProvider
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.first

/**
 * Handles Seller data access through the shared Supabase client.
 */
class SellerRepository(
    private val sessionProvider: AuthSessionProvider,
    private val clientProvider: () -> SupabaseClient? = {
        PreLuvSupabaseClient.clientOrNull()
    },
) {
    /**
     * Fetches active product categories.
     */
    suspend fun fetchActiveCategories(): Result<List<CategoryDto>> =
        runCatching {
            val client = requireSupabaseClient()

            client.from("categories")
                .select {
                    filter {
                        eq("is_active", true)
                    }
                }
                .decodeList<CategoryDto>()
        }

    /**
     * Fetches listings owned by the currently authenticated seller.
     */
    suspend fun fetchMyListings(): Result<List<ProductDto>> =
        runCatching {
            val client = requireSupabaseClient()
            val sellerId = requireSellerId(client)

            client.from("products")
                .select {
                    filter {
                        eq("seller_id", sellerId)
                    }
                }
                .decodeList<ProductDto>()
        }

    private fun requireSupabaseClient(): SupabaseClient {
        return requireNotNull(clientProvider()) {
            "Koneksi Supabase belum tersedia. Periksa konfigurasi aplikasi."
        }
    }

    private suspend fun requireSellerId(client: SupabaseClient): String {
        val session = sessionProvider.sessionState.first()

        check(session.isAuthenticated) {
            "Silakan login terlebih dahulu untuk membuka fitur Seller."
        }

        val authenticatedUserId = client.auth.currentUserOrNull()?.id

        check(!authenticatedUserId.isNullOrBlank()) {
            "Sesi login tidak ditemukan. Silakan login kembali."
        }

        check(session.userId == authenticatedUserId) {
            "Sesi akun tidak sesuai. Silakan login kembali."
        }

        return authenticatedUserId
    }
}
