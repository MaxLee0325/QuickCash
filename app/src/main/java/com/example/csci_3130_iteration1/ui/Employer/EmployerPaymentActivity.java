package com.example.csci_3130_iteration1.ui.Employer;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.csci_3130_iteration1.R;
import com.example.csci_3130_iteration1.firebase.JobOffersCRUD;
import com.example.csci_3130_iteration1.models.JobOffer;
import com.example.csci_3130_iteration1.util.PayPalConfig;
import com.paypal.android.sdk.payments.PayPalConfiguration;
import com.paypal.android.sdk.payments.PayPalPayment;
import com.paypal.android.sdk.payments.PayPalService;
import com.paypal.android.sdk.payments.PaymentActivity;
import com.paypal.android.sdk.payments.PaymentConfirmation;

import org.json.JSONException;
import org.json.JSONObject;

import java.math.BigDecimal;

public class EmployerPaymentActivity extends AppCompatActivity {

    private static final String TAG = EmployerPaymentActivity.class.getName();
    private ActivityResultLauncher<Intent> activityResultLauncher;
    private PayPalConfiguration payPalConfig;

    // UI Elements
    private EditText enterAmtET;
    private Button payNowBtn;
    private TextView paymentStatusTV;

    // The JobOffer to update after payment is complete.
    private JobOffer jobOffer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employer_payment);

        // Initialize UI elements.
        enterAmtET = findViewById(R.id.enterAmtET);
        payNowBtn = findViewById(R.id.payNowBtn);
        paymentStatusTV = findViewById(R.id.paymentStatusTV);

        // Retrieve JobOffer from intent extras.
        jobOffer = (JobOffer) getIntent().getSerializableExtra("jobOffer");
        if (jobOffer == null) {
            Log.e(TAG, "No JobOffer found in intent extras");
        } else {
            Log.i(TAG, "JobOffer retrieved: " + jobOffer.getJobOfferId());
        }

        // Configure PayPal.
        configPayPal();

        // Initialize the ActivityResultLauncher.
        initActivityLauncher();

        // Set the click listener for the Pay Now button.
        payNowBtn.setOnClickListener(v -> processPayment());

        // Back button listener.
        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> goBack());

        // Start the PayPal service.
        Intent serviceIntent = new Intent(this, PayPalService.class);
        serviceIntent.putExtra(PayPalService.EXTRA_PAYPAL_CONFIGURATION, payPalConfig);
        startService(serviceIntent);
    }

    private void goBack() {
        Intent intent = new Intent(this, EmployerViewOfferDetails.class);
        intent.putExtra("jobOffer", jobOffer);
        startActivity(intent);
        finish();
    }

    private void configPayPal() {
        payPalConfig = new PayPalConfiguration()
                .environment(PayPalConfiguration.ENVIRONMENT_SANDBOX)
                .clientId(PayPalConfig.PAYPAL_CLIENT_ID);
    }

    private void initActivityLauncher() {
        activityResultLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        PaymentConfirmation confirmation = result.getData()
                                .getParcelableExtra(PaymentActivity.EXTRA_RESULT_CONFIRMATION);
                        if (confirmation != null) {
                            try {
                                String paymentDetails = confirmation.toJSONObject().toString(4);
                                Log.i(TAG, paymentDetails);

                                JSONObject payObj = new JSONObject(paymentDetails);
                                JSONObject response = payObj.getJSONObject("response");
                                String payID = response.getString("id");
                                String state = response.getString("state");

                                // Update the UI with the payment details.
                                paymentStatusTV.setText(String.format("Payment %s with payment id %s", state, payID));

                                // Update the JobOffer's status to "Paid" and store the payment ID.
                                if (jobOffer != null) {
                                    jobOffer.setStatus("Paid");
                                    jobOffer.setPaymentId(payID);
                                    new JobOffersCRUD().updateJobOffer(this, jobOffer, jobOffer.getJobOfferId());
                                }

                                Toast.makeText(this, "Payment Successful", Toast.LENGTH_LONG).show();
                            } catch (JSONException e) {
                                Log.e(TAG, "Failed to parse payment confirmation.", e);
                            }
                        }
                    } else if (result.getResultCode() == PaymentActivity.RESULT_EXTRAS_INVALID) {
                        Log.d(TAG, "Launcher Result Invalid");
                    } else if (result.getResultCode() == Activity.RESULT_CANCELED) {
                        Log.d(TAG, "Launcher Result Cancelled");
                    }
                });
    }

    private void processPayment() {
        final String amount = enterAmtET.getText().toString();
        if (amount == null || amount.trim().isEmpty()) {
            Toast.makeText(this, "Please enter an amount.", Toast.LENGTH_SHORT).show();
            return;
        }
        final PayPalPayment payPalPayment = new PayPalPayment(new BigDecimal(amount), "CAD", "Job Payment", PayPalPayment.PAYMENT_INTENT_SALE);

        Intent paymentIntent = new Intent(this, PaymentActivity.class);
        paymentIntent.putExtra(PayPalService.EXTRA_PAYPAL_CONFIGURATION, payPalConfig);
        paymentIntent.putExtra(PaymentActivity.EXTRA_PAYMENT, payPalPayment);
        activityResultLauncher.launch(paymentIntent);
    }

    @Override
    public void onDestroy() {
        stopService(new Intent(this, PayPalService.class));
        super.onDestroy();
    }
}
