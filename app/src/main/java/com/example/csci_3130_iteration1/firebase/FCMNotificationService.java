package com.example.csci_3130_iteration1.firebase;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.ui.Employee.EmployeeViewOffers;
import com.example.csci_3130_iteration1.ui.Employer.EmployerViewOffers;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class FCMNotificationService extends FirebaseMessagingService {

    private static final String FIREBASE_MESSAGING_SCOPE = "https://www.googleapis.com/auth/firebase.messaging";
    private static final String POST_URL = "https://fcm.googleapis.com/v1/projects/csci-3130-iteration1/messages:send";
    private static final String SERVICE_NAME = "FCMNotificationService";

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        // Log the incoming message for debugging
        Log.d("FCM", "Message received: " + remoteMessage.getMessageId());

        // Check if the message contains a notification payload
        if (remoteMessage.getNotification() != null) {
            String title = remoteMessage.getNotification().getTitle();
            String body = remoteMessage.getNotification().getBody();
            showNotification(title, body); // Display the notification
        }
    }

    private void showNotification(String title, String messageBody) {
        // Get the NotificationManager
        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        Intent intent;
        if(title.equals("New Job Offer") || title.equals("Job complete!"))
            intent = new Intent(this, EmployeeViewOffers.class);
        else
            intent = new Intent(this, EmployerViewOffers.class);

        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        String channelId = "default_channel_id"; // Unique ID for the notification channel

        // For Android Oreo (API 26) and above, create a notification channel
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    channelId,
                    "Default Channel", // Channel name visible to users
                    NotificationManager.IMPORTANCE_DEFAULT // Importance level
            );
            notificationManager.createNotificationChannel(channel);
        }

        // Build the notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channelId)
                .setSmallIcon(R.drawable.ic_launcher_foreground) // Replace with your app's notification icon
                .setContentTitle(title)
                .setContentText(messageBody)
                .setAutoCancel(true) // Dismiss notification when tapped
                .setContentIntent(pendingIntent)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);
        int notificationId = (int) System.currentTimeMillis(); // Unique ID for the notification
        // Display the notification (use a unique ID to avoid overwriting previous notifications)
        notificationManager.notify(notificationId, builder.build());
    }


    public void sendNotification(String title, String message, String receiverToken, Context context) {
        RequestQueue queue = Volley.newRequestQueue(context);
        JSONObject requestBody = new JSONObject();

        try {
            JSONObject messageObject = new JSONObject();
            JSONObject notificationObject = new JSONObject();
            notificationObject.put("title", title);
            notificationObject.put("body", message);
            messageObject.put("token", receiverToken);
            messageObject.put("notification", notificationObject);
            requestBody.put("message", messageObject);
            JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, POST_URL, requestBody, response -> {
                Log.i(SERVICE_NAME, "Notification sent successfully");
            }, volleyError -> {
                Log.e(SERVICE_NAME, "Error sending notification");
            }) {
                @NonNull
                @Override
                public Map<String, String> getHeaders() {
                    String accessTokenValue = "";
                    try {
                        accessTokenValue = getAccessToken();
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                    Map<String, String> header = new HashMap<>();
                    header.put("Content-Type", "application/json");
                    header.put("Authorization", "Bearer " + accessTokenValue);
                    return header;
                }
            };
            queue.add(request);
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
    }

    public String getAccessToken() throws IOException {
        try{
            String jsonString = "{\n" +
                    "  \"type\": \"service_account\",\n" +
                    "  \"project_id\": \"csci-3130-iteration1\",\n" +
                    "  \"private_key_id\": \"7a4fd6ffa3eb2f4a87deeb6dac8d03db238370e9\",\n" +
                    "  \"private_key\": \"-----BEGIN PRIVATE KEY-----\\nMIIEuwIBADANBgkqhkiG9w0BAQEFAASCBKUwggShAgEAAoIBAQCXPFVsnh1CtWAv\\nW8QUtcaCElMdiWsXuEpAFG4KypRsM8XzDpPszvTs7ehevtpLXZCYm9bmbfgnQVbL\\nrMOuRQUs6EQ9ayfVl7B+r1vtgALFZWqlcQTt6chOkOZoXQNYxl4vWwXEBfJiQTFY\\nlREGM5nwMo2Q4aCQ4kfRGb+HkNPxs9sAlh8LnagvQa3nG5OsDge6Zppu7VSU/u53\\nywijSFx6OfFKgFB4AKmaRwJ0hNAEeR4cgEBxEsc4eVYOwlqCDVas2gMPY2uBubNO\\nm+EwGiLc2fxqifWrTc4oVLuHx75DqSEtNg0xPxZFhCFDnfsBe/5yQp80dg5LtOxw\\nQnN47BjhAgMBAAECgf8wiIqkhJ9rdrchPqQM0J48JdwrCRYnXu2yCmJ23TzKfInJ\\n83Ls6n2Q1HMWPdn6vUX2LXp9ZhxYS+W2ZNyL0Ig9OX1XaT+9zvM/nCVzZJgpusay\\nh/ccPgWHGKnknTHOI9q6djt4yDLTEjdM8A+uLc7UYfcSckm2flU+hV0xs2ogCvgP\\nH7AdTRfAg74aeHKBlf0gfvvu/8omtAUaXpPW9e7cCujC5SoV9Z+3J8srH+fj73CY\\nwInyk4ZKNbW2QAW88l9/5P4yAay65guPW6jyOTQDvae6NXUtRk2b/128tXZ8syin\\no8iNup8/5/50C1MmjfmGFtxu4n90e+6zzV5j9gECgYEAy1Noy3PtBLoGuKwzC7oQ\\n5/AOJHNvMRscP2OYxWVRRpO+Dp/2vxEmYBXUBW/jLO27QVun75wRISPX/CYwusUM\\nVf8yO6hJ9Swu+o45Mtrd02Y27qwFQLYW8BH8Z82oBrVozg1tpGE+nNo5dFngaYbu\\nTH0pweqmhc4rwpummSm8gsECgYEAvmpM8RCevjlbP5LnaJj3UNYBA2OsaBSZLsYe\\ntP6ib4c5DdOLZQUgacPnQZndKtnOOz+igxsOWScBIlwjA+XB2k18Gl3KOMvfVVoK\\n0eMx1Dr5s0qu3WC8lkKEUzfn0hlyuo5Afw+evC84HDsfHhipbGrv+O3czlJ8fk+O\\nUFeUviECgYBdPcTi+CiLcFvAuIc4K32xP27c3GrzVAFiOGRIsavR99LClizrdgvp\\nKFlwnNzLL8IduNCMmz9nuS5FHaZfIBoGHd+FaClyW263zB0C60equEccsJpAEMD4\\nGudrGu6hFPQY+iN7rHSwLYsHhmfZPN1vCj7qBJeU6PU8a3C88FzYgQKBgHyZCmfj\\nvDw1Q+RBuHLVRV/76QXSvwoMEIBu28ELrjbUgRzvBBPCWwdaTYS7reFQTIawiSLJ\\nHYZw42kcaT0vpr22XjLSlHS90xICrXnR9NUvEh2kDPCHUF/yfqwFtQfh5xTz6Hg8\\nPF5fd5Phi+chtBthjk2ROB86EoSEgldIN+iBAoGBALaXsABRJpl82IUBOCuZzVHy\\n2/fUngcu0E68edET3QBgjzzKyvfvdqkhecOv20A2vJ0Qra7rHUduFaQ8FqmQZI+8\\nJ7LFNiXU5EokfHUSzcCnph8y4ZRxbvC8+HNbmRzxr7Vee3GM9KcaPsiv2t/9eHUL\\nIP5dBriynquZ3dpDNYqZ\\n-----END PRIVATE KEY-----\\n\",\n" +
                    "  \"client_email\": \"firebase-adminsdk-fbsvc@csci-3130-iteration1.iam.gserviceaccount.com\",\n" +
                    "  \"client_id\": \"106678264024766283377\",\n" +
                    "  \"auth_uri\": \"https://accounts.google.com/o/oauth2/auth\",\n" +
                    "  \"token_uri\": \"https://oauth2.googleapis.com/token\",\n" +
                    "  \"auth_provider_x509_cert_url\": \"https://www.googleapis.com/oauth2/v1/certs\",\n" +
                    "  \"client_x509_cert_url\": \"https://www.googleapis.com/robot/v1/metadata/x509/firebase-adminsdk-fbsvc%40csci-3130-iteration1.iam.gserviceaccount.com\",\n" +
                    "  \"universe_domain\": \"googleapis.com\"\n" +
                    "}\n";

            InputStream stream = new ByteArrayInputStream(jsonString.getBytes(StandardCharsets.UTF_8));

            GoogleCredentials credentials = GoogleCredentials.fromStream(stream).createScoped(Arrays.asList(FIREBASE_MESSAGING_SCOPE));

            credentials.refresh();
            Log.i(SERVICE_NAME, "Access token: " + credentials.getAccessToken().getTokenValue());
            return credentials.getAccessToken().getTokenValue();
        } catch (IOException e){
            Log.e(SERVICE_NAME, "Error getting access token", e);
            return "error";
        }
    }
}
