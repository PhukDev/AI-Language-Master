package com.example.ailanguagemaster.ui.auth;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.example.ailanguagemaster.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class ForgotPasswordFragment extends Fragment {

    private AuthViewModel viewModel;
    private TextInputEditText emailEditText;
    private MaterialButton btnSendReset;
    private MaterialButton btnBackLogin;
    private ProgressBar progressBar;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_forgot_password, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        emailEditText = view.findViewById(R.id.email_edit_text);
        btnSendReset = view.findViewById(R.id.btn_send_reset);
        btnBackLogin = view.findViewById(R.id.btn_back_login);
        progressBar = view.findViewById(R.id.progress_bar);

        btnSendReset.setOnClickListener(v -> handleResetPassword());

        btnBackLogin.setOnClickListener(v -> {
            Navigation.findNavController(view).popBackStack();
        });
    }

    private void handleResetPassword() {
        String email = emailEditText.getText() != null ? emailEditText.getText().toString().trim() : "";

        if (TextUtils.isEmpty(email)) {
            emailEditText.setError("Vui lòng nhập email");
            return;
        }

        setLoading(true);

        viewModel.sendPasswordResetEmail(email)
                .addOnSuccessListener(aVoid -> {
                    setLoading(false);
                    showSuccessDialog(email);
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(getContext(), "Lỗi: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void setLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        btnSendReset.setEnabled(!isLoading);
        emailEditText.setEnabled(!isLoading);
    }

    private void showSuccessDialog(String email) {
        new MaterialAlertDialogBuilder(requireContext(), R.style.CustomAlertDialog)
                .setTitle("Đã gửi email khôi phục")
                .setMessage("Chúng tôi đã gửi một liên kết đặt lại mật khẩu đến " + email + ". Vui lòng kiểm tra hộp thư của bạn (kể cả thư mục Spam).")
                .setPositiveButton("Quay lại đăng nhập", (dialog, which) -> {
                    Navigation.findNavController(requireView()).popBackStack();
                })
                .setCancelable(false)
                .show();
    }
}
