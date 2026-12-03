package com.example.ticketsave.data.model

import com.google.gson.annotations.SerializedName

data class TicketDto(
    @SerializedName("id") val id: String?,
    @SerializedName("title") val title: String?,
    @SerializedName("category") val category: String?,
    @SerializedName("location") val location: String?,
    @SerializedName("date") val date: String?,
    @SerializedName("time") val time: String?,
    @SerializedName("price") val price: Double?,
    @SerializedName("originalPrice") val originalPrice: Double?,
    @SerializedName("rating") val rating: Double?,
    @SerializedName("soldCount") val soldCount: Int?,
    @SerializedName("description") val description: String?,
    @SerializedName("highlights") val highlights: List<String>?,
    @SerializedName("organizer") val organizer: String?,
    @SerializedName("distance") val distance: String?,
    @SerializedName("isFavorite") val isFavorite: Boolean?,
    @SerializedName("artistName") val artistName: String?,
    @SerializedName("artistAvatar") val artistAvatar: String?,
    @SerializedName("trackerCount") val trackerCount: Int?,
    @SerializedName("lineup") val lineup: List<String>?,
    @SerializedName("venueName") val venueName: String?,
    @SerializedName("venueCity") val venueCity: String?,
    @SerializedName("ticketStatus") val ticketStatus: String?
) {
    fun toDomainModel(): Ticket {
        return Ticket(
            id = id ?: "T000",
            title = title ?: "Sự kiện TicketSave API",
            category = category ?: "Sự kiện",
            location = location ?: "Hà Nội",
            date = date ?: "Hôm nay",
            time = time ?: "19:00",
            price = price ?: 100000.0,
            originalPrice = originalPrice ?: 150000.0,
            rating = rating ?: 4.8,
            soldCount = soldCount ?: 100,
            description = description ?: "Thông tin từ API chính thức.",
            highlights = highlights ?: emptyList(),
            organizer = organizer ?: "TicketSave Partner",
            distance = distance ?: "1.0 km",
            isFavorite = isFavorite ?: false,
            artistName = artistName ?: "",
            artistAvatar = artistAvatar ?: "🎟️",
            trackerCount = trackerCount ?: 1000,
            lineup = lineup ?: emptyList(),
            venueName = venueName ?: location ?: "",
            venueCity = venueCity ?: "Hà Nội",
            ticketStatus = ticketStatus ?: "available"
        )
    }
}

data class ArtistDto(
    @SerializedName("id") val id: String?,
    @SerializedName("name") val name: String?,
    @SerializedName("avatarEmoji") val avatarEmoji: String?,
    @SerializedName("genre") val genre: String?,
    @SerializedName("trackerCount") val trackerCount: Int?,
    @SerializedName("upcomingEventsCount") val upcomingEventsCount: Int?,
    @SerializedName("isTracking") val isTracking: Boolean?
) {
    fun toDomainModel(): Artist {
        return Artist(
            id = id ?: "A00",
            name = name ?: "Nghệ sĩ API",
            avatarEmoji = avatarEmoji ?: "🎤",
            genre = genre ?: "V-Pop",
            trackerCount = trackerCount ?: 10000,
            upcomingEventsCount = upcomingEventsCount ?: 1,
            isTracking = isTracking ?: false
        )
    }
}
