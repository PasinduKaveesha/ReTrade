package lk.jiat.v1.retradeadmin.network;

import java.util.List;
import java.util.Map;
import lk.jiat.v1.retradeadmin.model.Auction;
import lk.jiat.v1.retradeadmin.model.Bid;
import lk.jiat.v1.retradeadmin.model.Payment;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.*;

public interface ApiService {

    // Dashboard
    @GET("api/admin/stats")
    Call<Map<String, Object>> getStats();

    // Auctions
    @GET("api/admin/auctions")
    Call<List<Auction>> getAllAuctions();

    @POST("api/auctions")
    Call<Auction> createAuction(@Body Auction auction);

    @PUT("api/admin/auctions/{itemId}")
    Call<Auction> updateAuction(
            @Path("itemId") String itemId,
            @Body Auction auction);

    @DELETE("api/admin/auctions/{itemId}")
    Call<Void> deleteAuction(
            @Path("itemId") String itemId);

    @GET("api/admin/auctions/{itemId}/bids")
    Call<List<Bid>> getBidsForAuction(
            @Path("itemId") String itemId);

    // Payments
    @GET("api/admin/payments")
    Call<List<Payment>> getAllPayments();

    @PUT("api/admin/payments/{id}/mark-paid")
    Call<Payment> markPaymentPaid(
            @Path("id") Long id);

    // Email
    @POST("api/email/welcome")
    Call<String> sendWelcomeEmail(
            @Query("email") String email,
            @Query("name") String name,
            @Query("memberTag") String memberTag);

    // Notifications
    @POST("api/notifications/new-auction")
    Call<ResponseBody> notifyNewAuction(
            @Query("title") String title,
            @Query("category") String category);
}
