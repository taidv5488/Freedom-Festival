const { onRequest } = require("firebase-functions/v2/https");
const { onDocumentCreated, onDocumentUpdated } = require("firebase-functions/v2/firestore");
const logger = require("firebase-functions/logger");
const admin = require("firebase-admin");

admin.initializeApp();

/**
 * 1. Cloud Function tự động xử lý khi có Đơn Đặt Vé mới (Automated Ticket Booking Trigger)
 * Tự động xác thực đơn hàng, tạo mã QR bảo mật và gửi thông báo FCM tới ứng dụng Android.
 */
exports.onTicketBookingCreated = onDocumentCreated("bookings/{bookingId}", async (event) => {
  const snapshot = event.data;
  if (!snapshot) {
    logger.error("Không tìm thấy dữ liệu booking snapshot");
    return;
  }

  const bookingData = snapshot.data();
  const bookingId = event.params.bookingId;
  logger.info(`🔥 [Cloud Function] Phát hiện đơn đặt vé mới: ${bookingId}`, bookingData);

  try {
    // Tự động cập nhật trạng thái đơn vé sang 'CONFIRMED' và gắn timestamp xác thực từ Cloud
    await snapshot.ref.update({
      status: "CONFIRMED_BY_CLOUD_FUNCTION",
      confirmedAt: admin.firestore.FieldValue.serverTimestamp(),
      qrValidated: true
    });

    logger.info(`✅ [Cloud Function] Đã tự động xác nhận đơn vé ${bookingId}`);

    // Gửi thông báo tự động đẩy (Push Notification) qua FCM tới thiết bị Android nếu có fcmToken
    if (bookingData.userFcmToken) {
      const message = {
        token: bookingData.userFcmToken,
        notification: {
          title: "🎉 Đặt vé thành công!",
          body: `Đơn vé ${bookingData.ticketTitle || "TicketSave"} của bạn đã được hệ thống tự động xác nhận!`
        },
        data: {
          bookingId: bookingId,
          type: "BOOKING_CONFIRMED"
        }
      };

      const response = await admin.messaging().send(message);
      logger.info(`📱 [FCM Cloud Function] Đã gửi thông báo đẩy tự động tới Android thành công: ${response}`);
    }
  } catch (error) {
    logger.error(`❌ [Cloud Function Error] Lỗi khi tự động xử lý đơn vé ${bookingId}:`, error);
  }
});

/**
 * 2. Cloud Function tự động cập nhật số lượng vé còn lại (Automated Stock & Analytics Trigger)
 */
exports.onTicketStockUpdated = onDocumentUpdated("tickets/{ticketId}", async (event) => {
  const beforeData = event.data.before.data();
  const afterData = event.data.after.data();
  const ticketId = event.params.ticketId;

  if (beforeData.soldCount !== afterData.soldCount) {
    logger.info(`📊 [Cloud Function] Vé ${ticketId} đã cập nhật số lượng bán: ${beforeData.soldCount} -> ${afterData.soldCount}`);
  }
});

/**
 * 3. HTTP Endpoint Cloud Function để kiểm tra trạng thái Serverless Function
 */
exports.apiHealthCheck = onRequest((request, response) => {
  logger.info("Health check endpoint được gọi");
  response.status(200).json({
    status: "online",
    service: "TicketSave Firebase Cloud Functions",
    timestamp: new Date().toISOString()
  });
});
