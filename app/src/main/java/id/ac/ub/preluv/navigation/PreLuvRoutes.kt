package id.ac.ub.preluv.navigation

/**
 * Typed route constants shared across Auth, Buyer (Modul 2), Seller (Modul 1), and Admin (Modul 3).
 */
object PreLuvRoutes {
    // Modul 1 Seller
    const val SELLER_HOME = "seller/home"
    const val SELLER_CREATE = "seller/create"
    const val SELLER_CREATE_SIZE = "seller/create/size"
    const val SELLER_CREATE_PHOTO = "seller/create/photo"
    const val SELLER_CREATE_PREVIEW = "seller/create/preview"
    const val SELLER_ORDERS = "seller/orders"
    const val SELLER_OFFERS = "seller/offers"

    const val SELLER_EDIT = "seller/edit/{listingId}"
    fun sellerEdit(listingId: String): String = "seller/edit/$listingId"

    // Phase A / Auth & Onboarding
    const val ONBOARDING = "auth/onboarding"
    const val AUTH_WELCOME = "auth/welcome"
    const val AUTH_LOGIN = "auth/login"
    const val AUTH_SIGNUP = "auth/signup"
    const val AUTH_RECOVERY = "auth/recovery"
    const val DISTRICT_PICKER = "auth/district"

    // Modul 2 Buyer
    const val BUYER_HOME = "buyer/home"
    const val BUYER_DETAIL = "buyer/detail/{listingId}"
    const val BUYER_FAVORITES = "buyer/favorites"
    const val BUYER_CHAT = "buyer/chat/{conversationId}"
    const val BUYER_CHAT_LIST = "buyer/chats"
    fun buyerDetail(listingId: String): String = "buyer/detail/$listingId"
    fun buyerChat(conversationId: String): String = "buyer/chat/$conversationId"

    // Account & Modul 3 Admin
    const val ACCOUNT_HOME = "account/home"
    const val ADMIN_DASHBOARD = "admin/dashboard"
    const val ADMIN_CATEGORIES = "admin/categories"
    const val ADMIN_MODERATION = "admin/moderation"
    const val ADMIN_MODERATION_DETAIL = "admin/moderation/{listingId}"
    const val ADMIN_REPORTS = "admin/reports"
    const val ADMIN_BLOCKS = "admin/blocks"
    const val ADMIN_DELETION = "admin/deletion"
    fun adminModerationDetail(listingId: String): String = "admin/moderation/$listingId"
}
