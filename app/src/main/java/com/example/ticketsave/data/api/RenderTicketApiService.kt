package com.example.ticketsave.data.api

import com.example.ticketsave.data.model.RenderArtistDto
import com.example.ticketsave.data.model.RenderCategoryDto
import com.example.ticketsave.data.model.RenderEventDto
import com.example.ticketsave.data.model.RenderEventsPaginatedResponse
import com.example.ticketsave.data.model.RenderOrderRequest
import com.example.ticketsave.data.model.RenderOrderResponse
import com.example.ticketsave.data.model.RenderVenueDto
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// Interface kết nối TicketSave Backend API triển khai trên Render Free Tier Server
interface RenderTicketApiService {

    // 1. Lấy danh sách danh mục (concert, music, festival, culture, film, sport, travel)
    @GET("categories")
    suspend fun getCategories(): List<RenderCategoryDto>

    // 1b. Lấy danh sách nghệ sĩ
    @GET("artists")
    suspend fun getArtists(
        @Query("q") query: String? = null,
        @Query("genre") genre: String? = null
    ): List<RenderArtistDto>

    // 2a. Lấy danh sách sự kiện kèm bộ lọc nâng cao (Trường hợp Server trả về Paginated Object)
    @GET("events")
    suspend fun getEventsPaginated(
        @Query("category") category: String? = null,
        @Query("city") city: String? = null,
        @Query("q") query: String? = null,
        @Query("min_price") minPrice: Double? = null,
        @Query("max_price") maxPrice: Double? = null,
        @Query("from_date") fromDate: String? = null,
        @Query("to_date") toDate: String? = null,
        @Query("featured") featured: Boolean? = null,
        @Query("status") status: String? = null,
        @Query("sort") sort: String? = null,
        @Query("page") page: Int? = 1,
        @Query("limit") limit: Int? = 100
    ): RenderEventsPaginatedResponse

    // 2b. Lấy danh sách sự kiện (Trường hợp Server trả về Mảng JSON Array trực tiếp)
    @GET("events")
    suspend fun getEventsList(
        @Query("category") category: String? = null,
        @Query("city") city: String? = null,
        @Query("q") query: String? = null
    ): List<RenderEventDto>

    // 3. Lấy chi tiết 1 sự kiện
    @GET("events/{id}")
    suspend fun getEventById(@Path("id") id: String): RenderEventDto

    // 4. Lấy danh sách địa điểm
    @GET("venues")
    suspend fun getVenues(): List<RenderVenueDto>

    // 5. Lấy chi tiết địa điểm
    @GET("venues/{id}")
    suspend fun getVenueById(@Path("id") id: String): RenderVenueDto

    // 6. Tạo đơn đặt vé mới
    @POST("orders")
    suspend fun createOrder(@Body orderRequest: RenderOrderRequest): RenderOrderResponse

    // 7. Lấy danh sách đơn vé theo userId
    @GET("orders")
    suspend fun getUserOrders(@Query("userId") userId: String): List<RenderOrderResponse>

    // 8. Lấy chi tiết đơn vé
    @GET("orders/{id}")
    suspend fun getOrderById(@Path("id") id: String): RenderOrderResponse
}

// Client khởi tạo Retrofit kết nối Render Backend API với cấu hình Timeout 60s cho Render Cold Start
object RenderTicketApiClient {
    private var baseUrl = "https://ticketsave-api.onrender.com/"

    fun setCustomRenderBaseUrl(url: String) {
        val formatted = if (url.endsWith("/")) url else "$url/"
        baseUrl = formatted
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    // OkHttpClient cấu hình Timeout 60 giây chờ Render Free Server khởi động (30-50s)
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val apiService: RenderTicketApiService by lazy {
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RenderTicketApiService::class.java)
    }
}
