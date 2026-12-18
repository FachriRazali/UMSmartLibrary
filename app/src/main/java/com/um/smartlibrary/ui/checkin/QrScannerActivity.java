package com.um.smartlibrary.ui.checkin;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.zxing.ResultPoint;
import com.journeyapps.barcodescanner.BarcodeCallback;
import com.journeyapps.barcodescanner.BarcodeResult;
import com.um.smartlibrary.databinding.ActivityQrScannerBinding;

import java.util.List;

/**
 * Embedded ZXing camera QR scanner with minimalist translucent overlay.
 */
public class QrScannerActivity extends AppCompatActivity {

    public static final String EXTRA_QR_RESULT = "extra_qr_result";

    private ActivityQrScannerBinding binding;
    private boolean hasScanned = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityQrScannerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.barcodeScanner.setStatusText("");
        binding.barcodeScanner.decodeContinuous(new BarcodeCallback() {
            @Override
            public void barcodeResult(BarcodeResult result) {
                if (hasScanned || result == null || result.getText() == null) {
                    return;
                }
                hasScanned = true;
                Intent data = new Intent();
                data.putExtra(EXTRA_QR_RESULT, result.getText());
                setResult(RESULT_OK, data);
                finish();
            }

            @Override
            public void possibleResultPoints(List<ResultPoint> resultPoints) {
                // No-op
            }
        });

        binding.btnCloseScanner.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        binding.barcodeScanner.resume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        binding.barcodeScanner.pause();
    }
}
