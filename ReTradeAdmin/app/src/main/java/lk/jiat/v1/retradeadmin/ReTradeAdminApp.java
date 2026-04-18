package lk.jiat.v1.retradeadmin;

import android.app.Application;
import com.google.firebase.FirebaseApp;

public class ReTradeAdminApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        FirebaseApp.initializeApp(this);
    }
}