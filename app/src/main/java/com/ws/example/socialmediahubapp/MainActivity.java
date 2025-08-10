package com.ws.example.socialmediahubapp; // IMPORTANT: Replace with your actual package name

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    // UI Elements
    private TextInputEditText postEditText;
    private ImageView selectedImageView;
    private Button selectImageButton;
    private Button shareButton;

    // Checkboxes (for conceptual platform selection)
    private CheckBox checkFacebook, checkTwitter, checkInstagram, checkWhatsApp, checkOther;

    // URI to store the selected image
    private Uri selectedImageUri = null;

    // ActivityResultLauncher for picking an image from gallery
    private ActivityResultLauncher<String> pickImageLauncher;

    // Request code for permissions
    private static final int REQUEST_READ_EXTERNAL_STORAGE = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize UI elements
        postEditText = findViewById(R.id.postEditText);
        selectedImageView = findViewById(R.id.selectedImageView);
        selectImageButton = findViewById(R.id.selectImageButton);
        shareButton = findViewById(R.id.shareButton);

        checkFacebook = findViewById(R.id.checkFacebook);
        checkTwitter = findViewById(R.id.checkTwitter);
        checkInstagram = findViewById(R.id.checkInstagram);
        checkWhatsApp = findViewById(R.id.checkWhatsApp);
        checkOther = findViewById(R.id.checkOther);

        // Initialize ActivityResultLauncher for image picking
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(), // Contract to get content (e.g., image)
                uri -> {
                    if (uri != null) {
                        selectedImageUri = uri;
                        selectedImageView.setImageURI(uri); // Display the selected image
                        selectedImageView.setScaleType(ImageView.ScaleType.CENTER_CROP); // Adjust scale type for better fit
                    } else {
                        selectedImageUri = null; // Clear URI if no image was selected
                        selectedImageView.setImageResource(R.drawable.ic_image_placeholder); // Reset to placeholder
                        selectedImageView.setScaleType(ImageView.ScaleType.CENTER_INSIDE); // Reset scale type
                    }
                }
        );

        // Set click listener for selecting image
        selectImageButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkAndRequestPermissionsAndPickImage();
            }
        });

        // Set click listener for sharing content
        shareButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareContent();
            }
        });
    }

    /**
     * Checks for necessary permissions (READ_EXTERNAL_STORAGE) and requests them if not granted.
     * Then initiates the image picking process.
     */
    private void checkAndRequestPermissionsAndPickImage() {
        // For Android 13 (API 33) and above, use READ_MEDIA_IMAGES
        // For older versions, use READ_EXTERNAL_STORAGE
        String permission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ?
                Manifest.permission.READ_MEDIA_IMAGES :
                Manifest.permission.READ_EXTERNAL_STORAGE;

        if (ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
            // Permission already granted, proceed to pick image
            pickImage();
        } else {
            // Permission not granted, request it
            requestPermissions(new String[]{permission}, REQUEST_READ_EXTERNAL_STORAGE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_READ_EXTERNAL_STORAGE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted, pick image
                pickImage();
            } else {
                // Permission denied
                Toast.makeText(this, "Permission denied to read external storage. Cannot select image.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    /**
     * Launches the image picker intent.
     */
    private void pickImage() {
        pickImageLauncher.launch("image/*"); // Mime type for all image types
    }

    /**
     * Gathers content and initiates the Android Share Sheet.
     */
    private void shareContent() {
        String postText = postEditText.getText().toString().trim();

        // Validate content
        if (TextUtils.isEmpty(postText) && selectedImageUri == null) {
            Toast.makeText(this, "Please enter some text or select an image to share.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Build the share Intent
        Intent shareIntent = new Intent();
        if (selectedImageUri != null) {
            // If an image is selected, use ACTION_SEND for single image + text
            shareIntent.setAction(Intent.ACTION_SEND);
            shareIntent.putExtra(Intent.EXTRA_STREAM, selectedImageUri);
            shareIntent.setType("image/*"); // Set type to image
            // Grant URI read permission to the receiving app
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } else {
            // If only text, use ACTION_SEND for plain text
            shareIntent.setAction(Intent.ACTION_SEND);
            shareIntent.setType("text/plain"); // Set type to plain text
        }

        // Add the text content
        if (!TextUtils.isEmpty(postText)) {
            shareIntent.putExtra(Intent.EXTRA_TEXT, postText);
        }

        // Log selected platforms (conceptual, as actual sharing is via system share sheet)
        List<String> selectedPlatforms = new ArrayList<>();
        if (checkFacebook.isChecked()) selectedPlatforms.add(getString(R.string.platform_facebook));
        if (checkTwitter.isChecked()) selectedPlatforms.add(getString(R.string.platform_twitter));
        if (checkInstagram.isChecked()) selectedPlatforms.add(getString(R.string.platform_instagram));
        if (checkWhatsApp.isChecked()) selectedPlatforms.add(getString(R.string.platform_whatsapp));
        if (checkOther.isChecked()) selectedPlatforms.add(getString(R.string.platform_other));

        if (!selectedPlatforms.isEmpty()) {
            Toast.makeText(this, "Preparing to share to: " + TextUtils.join(", ", selectedPlatforms), Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, "No specific platforms selected, sharing to all compatible apps.", Toast.LENGTH_SHORT).show();
        }

        // Create a chooser dialog to let the user select the target app
        try {
            startActivity(Intent.createChooser(shareIntent, "Share content via..."));
        } catch (Exception e) {
            Toast.makeText(this, "No apps found to handle this share action.", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }
}