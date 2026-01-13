
package com.example.csci_3130_iteration1.firebase;
import android.os.Bundle;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.util.Log;
import com.example.csci_3130_iteration1.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.example.csci_3130_iteration1.R;
public class Firebase extends AppCompatActivity {
    private String DB_URL = "https://csci-3130-iteration1-default-rtdb.firebaseio.com/";
    private FirebaseDatabase database;
    private DatabaseReference dbref;
    TextView textview;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_firebase);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        textview = findViewById(R.id.textView);
        initializeConnectDatabase();
        writeToDB();
        readFromDB();
    }
    private void initializeConnectDatabase(){
        database = FirebaseDatabase.getInstance(DB_URL);
        dbref = database.getReference("message");
    }
    private void writeToDB(){
        dbref.setValue("Hello World!");
    }
    private void readFromDB(){
        dbref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String value = snapshot.getValue(String.class);
                textview.setText(value);
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FirebaseError", "Database operation cancelled", error.toException());
            }
        });
    }
}