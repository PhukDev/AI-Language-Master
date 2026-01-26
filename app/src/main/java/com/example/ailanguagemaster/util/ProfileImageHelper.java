package com.example.ailanguagemaster.util;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.Base64;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;

/**
 * Utility class for handling profile pictures.
 * Stores images locally and converts to Base64 for cloud sync.
 */
@Singleton
public class ProfileImageHelper {
    private static final String PROFILE_IMAGE_DIR = "profile_images";
    private static final String PROFILE_IMAGE_NAME = "avatar.jpg";
    private static final int MAX_IMAGE_SIZE = 200; // 200x200 pixels
    private static final int COMPRESSION_QUALITY = 70;
    
    private final Context context;
    
    @Inject
    public ProfileImageHelper(@ApplicationContext Context context) {
        this.context = context;
    }
    
    /**
     * Save profile image from URI to local storage.
     * Returns the local file path or null if failed.
     */
    public String saveProfileImage(Uri uri, String userId) {
        try {
            // Load and resize image
            InputStream inputStream = context.getContentResolver().openInputStream(uri);
            Bitmap originalBitmap = BitmapFactory.decodeStream(inputStream);
            if (inputStream != null) inputStream.close();
            
            if (originalBitmap == null) return null;
            
            // Resize to square
            Bitmap resizedBitmap = resizeToSquare(originalBitmap, MAX_IMAGE_SIZE);
            originalBitmap.recycle();
            
            // Save to local storage
            File imageDir = new File(context.getFilesDir(), PROFILE_IMAGE_DIR);
            if (!imageDir.exists()) imageDir.mkdirs();
            
            File imageFile = new File(imageDir, userId + "_" + PROFILE_IMAGE_NAME);
            FileOutputStream fos = new FileOutputStream(imageFile);
            resizedBitmap.compress(Bitmap.CompressFormat.JPEG, COMPRESSION_QUALITY, fos);
            fos.flush();
            fos.close();
            
            resizedBitmap.recycle();
            return imageFile.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Get local profile image file for user.
     */
    public File getProfileImageFile(String userId) {
        File imageDir = new File(context.getFilesDir(), PROFILE_IMAGE_DIR);
        File imageFile = new File(imageDir, userId + "_" + PROFILE_IMAGE_NAME);
        return imageFile.exists() ? imageFile : null;
    }
    
    /**
     * Convert image to Base64 string for Firestore sync.
     */
    public String imageToBase64(String userId) {
        File imageFile = getProfileImageFile(userId);
        if (imageFile == null) return null;
        
        try {
            Bitmap bitmap = BitmapFactory.decodeFile(imageFile.getAbsolutePath());
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, COMPRESSION_QUALITY, baos);
            byte[] bytes = baos.toByteArray();
            bitmap.recycle();
            return Base64.encodeToString(bytes, Base64.DEFAULT);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Save Base64 string from Firestore to local file.
     */
    public String base64ToImage(String base64, String userId) {
        if (base64 == null || base64.isEmpty()) return null;
        
        try {
            byte[] bytes = Base64.decode(base64, Base64.DEFAULT);
            Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
            if (bitmap == null) return null;
            
            File imageDir = new File(context.getFilesDir(), PROFILE_IMAGE_DIR);
            if (!imageDir.exists()) imageDir.mkdirs();
            
            File imageFile = new File(imageDir, userId + "_" + PROFILE_IMAGE_NAME);
            FileOutputStream fos = new FileOutputStream(imageFile);
            bitmap.compress(Bitmap.CompressFormat.JPEG, COMPRESSION_QUALITY, fos);
            fos.flush();
            fos.close();
            bitmap.recycle();
            
            return imageFile.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Resize bitmap to square with given size.
     */
    private Bitmap resizeToSquare(Bitmap bitmap, int size) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int minDimension = Math.min(width, height);
        
        // Crop to square from center
        int x = (width - minDimension) / 2;
        int y = (height - minDimension) / 2;
        Bitmap cropped = Bitmap.createBitmap(bitmap, x, y, minDimension, minDimension);
        
        // Scale to target size
        Bitmap scaled = Bitmap.createScaledBitmap(cropped, size, size, true);
        if (cropped != bitmap) cropped.recycle();
        
        return scaled;
    }
    
    /**
     * Delete profile image for user.
     */
    public void deleteProfileImage(String userId) {
        File imageFile = getProfileImageFile(userId);
        if (imageFile != null && imageFile.exists()) {
            imageFile.delete();
        }
    }
}
