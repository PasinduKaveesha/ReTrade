package lk.jiat.v1.retrade.netowrk;


import java.util.List;
import lk.jiat.v1.retrade.model.Auction;
import lk.jiat.v1.retrade.model.Bid;
import lk.jiat.v1.retrade.model.Payment;
import lk.jiat.v1.retrade.model.Watchlist;
import retrofit2.Call;
import retrofit2.http.*;

public interface ApiService {

    @GET("api/auctions")
    Call<List<Auction>> getAllAuctions();

    @GET("api/auctions/active")
    Call<List<Auction>> getActiveAuctions();

    @GET("api/auctions/{itemId}")
    Call<Auction> getAuctionById(@Path("itemId") String itemId);

    @GET("api/auctions/category/{category}")
    Call<List<Auction>> getAuctionsByCategory(
            @Path("category") String category);

    @POST("api/bids")
    Call<Bid> placeBid(@Body Bid bid);

    @GET("api/bids/user/{userId}")
    Call<List<Bid>> getBidsByUser(@Path("userId") String userId);

    @POST("api/payments")
    Call<Payment> savePayment(@Body Payment payment);

    @GET("api/payments/check")
    Call<Boolean> checkFeePaid(
            @Query("userId") String userId,
            @Query("itemId") String itemId);

    @GET("api/payments/check-pickup")
    Call<Boolean> checkPickupPayment(
            @Query("userId") String userId,
            @Query("itemId") String itemId);

    @GET("api/watchlist/{userId}")
    Call<List<Auction>> getWatchlist(@Path("userId") String userId);

    @POST("api/watchlist")
    Call<Watchlist> addToWatchlist(@Body Watchlist watchlist);

    @DELETE("api/watchlist/{userId}/{itemId}")
    Call<Void> removeFromWatchlist(
            @Path("userId") String userId,
            @Path("itemId") String itemId);

    @GET("api/watchlist/check/{userId}/{itemId}")
    Call<Boolean> checkWatchlist(
            @Path("userId") String userId,
            @Path("itemId") String itemId);

    @POST("api/email/welcome")
    Call<String> sendWelcomeEmail(
            @Query("email") String email,
            @Query("name") String name,
            @Query("memberTag") String memberTag);
}