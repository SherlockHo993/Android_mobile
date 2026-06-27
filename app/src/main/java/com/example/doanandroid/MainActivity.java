package com.example.doanandroid;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.transition.AutoTransition;
import android.transition.TransitionManager;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Button;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class MainActivity extends AppCompatActivity {

    // Set the Firebase Realtime Database URL
    // If your database is in the US, change it to "https://doanandroid-84166-default-rtdb.firebaseio.com"
    private static final String FIREBASE_DATABASE_URL = "https://doanandroid-84166-default-rtdb.asia-southeast1.firebasedatabase.app";

    private View mainRootView;
    private View headerInfo;
    private com.google.android.material.card.MaterialCardView cardForm;
    private View socialSection;

    // Forms
    private LinearLayout layoutLogin;
    private LinearLayout layoutRegister;

    // Login Form Views
    private EditText etLoginUsername;
    private EditText etLoginPassword;
    private ImageView btnTogglePasswordLogin;
    private TextView tvForgotPassword;
    private FrameLayout btnLoginContainer;
    private TextView tvLoginBtnText;
    private ProgressBar pbLoginLoading;
    private ImageView ivLoginSuccess;
    private TextView tvSwitchToRegister;

    // Register Form Views
    private EditText etRegisterName;
    private EditText etRegisterUsername;
    private EditText etRegisterPassword;
    private ImageView btnTogglePasswordRegister;
    private FrameLayout btnRegisterContainer;
    private TextView tvRegisterBtnText;
    private ProgressBar pbRegisterLoading;
    private ImageView ivRegisterSuccess;
    private TextView tvSwitchToLogin;

    // Social Login Buttons
    private FrameLayout btnGoogle;
    private FrameLayout btnFacebook;
    private FrameLayout btnApple;

    // Control States
    private boolean isPasswordVisibleLogin = false;
    private boolean isPasswordVisibleRegister = false;
    private boolean isLoggingIn = false;
    private boolean isRegistering = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Bind root layout and set up edge-to-edge transparency
        mainRootView = findViewById(R.id.main);
        headerInfo = findViewById(R.id.header_info);
        cardForm = findViewById(R.id.card_form);
        socialSection = findViewById(R.id.social_section);

        ViewCompat.setOnApplyWindowInsetsListener(mainRootView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            // Flow the wave header underneath the status bar (top padding = 0)
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            
            // Pad the logo/title layout so it sits safely below system status icons
            if (headerInfo != null) {
                headerInfo.setPadding(0, systemBars.top, 0, 0);
            }
            return insets;
        });

        // Initialize Form Layout containers
        layoutLogin = findViewById(R.id.layout_login);
        layoutRegister = findViewById(R.id.layout_register);

        // Initialize Login fields & buttons
        etLoginUsername = findViewById(R.id.et_login_username);
        etLoginPassword = findViewById(R.id.et_login_password);
        btnTogglePasswordLogin = findViewById(R.id.btn_toggle_password_login);
        tvForgotPassword = findViewById(R.id.tv_forgot_password);
        btnLoginContainer = findViewById(R.id.btn_login_container);
        tvLoginBtnText = findViewById(R.id.tv_login_btn_text);
        pbLoginLoading = findViewById(R.id.pb_login_loading);
        ivLoginSuccess = findViewById(R.id.iv_login_success);
        tvSwitchToRegister = findViewById(R.id.tv_switch_to_register);

        // Initialize Register fields & buttons
        etRegisterName = findViewById(R.id.et_register_name);
        etRegisterUsername = findViewById(R.id.et_register_username);
        etRegisterPassword = findViewById(R.id.et_register_password);
        btnTogglePasswordRegister = findViewById(R.id.btn_toggle_password_register);
        btnRegisterContainer = findViewById(R.id.btn_register_container);
        tvRegisterBtnText = findViewById(R.id.tv_register_btn_text);
        pbRegisterLoading = findViewById(R.id.pb_register_loading);
        ivRegisterSuccess = findViewById(R.id.iv_register_success);
        tvSwitchToLogin = findViewById(R.id.tv_switch_to_login);

        // Initialize Social media components
        btnGoogle = findViewById(R.id.btn_google);
        btnFacebook = findViewById(R.id.btn_facebook);
        btnApple = findViewById(R.id.btn_apple);

        // Set up interactions
        setupPasswordToggles();
        setupFormSwitching();
        setupFormSubmissions();
        setupSocialButtons();

        // Run the beautiful entry animations
        runEntranceAnimations();

        // Thêm dòng này vào cuối hàm onCreate() để đồng bộ dữ liệu mẫu lên Firebase
        DataSeeder.seedData();
    }

    /**
     * Helper method to safely retrieve the Firebase Database Reference.
     * Handles missing Database URL config in google-services.json.
     */
    private DatabaseReference getUsersDatabaseReference() {
        return FirebaseDatabase.getInstance(FIREBASE_DATABASE_URL).getReference("users");
    }

    /**
     * Staggered entry animation when the application opens.
     */
    private void runEntranceAnimations() {
        Animation slideUpHeader = AnimationUtils.loadAnimation(this, R.anim.slide_up_fade_in);
        Animation slideUpCard = AnimationUtils.loadAnimation(this, R.anim.slide_up_fade_in);
        Animation slideUpSocial = AnimationUtils.loadAnimation(this, R.anim.slide_up_fade_in);

        // Stagger components using offset delays
        slideUpCard.setStartOffset(150);
        slideUpSocial.setStartOffset(300);

        headerInfo.startAnimation(slideUpHeader);
        cardForm.startAnimation(slideUpCard);
        socialSection.startAnimation(slideUpSocial);
    }

    /**
     * Toggle password mask/unmask and tint the eye icon.
     */
    private void setupPasswordToggles() {
        btnTogglePasswordLogin.setOnClickListener(v -> {
            isPasswordVisibleLogin = !isPasswordVisibleLogin;
            if (isPasswordVisibleLogin) {
                etLoginPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                btnTogglePasswordLogin.setColorFilter(getResources().getColor(R.color.primary_purple));
            } else {
                etLoginPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                btnTogglePasswordLogin.setColorFilter(getResources().getColor(R.color.text_muted));
            }
            etLoginPassword.setSelection(etLoginPassword.getText().length());
        });

        btnTogglePasswordRegister.setOnClickListener(v -> {
            isPasswordVisibleRegister = !isPasswordVisibleRegister;
            if (isPasswordVisibleRegister) {
                etRegisterPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                btnTogglePasswordRegister.setColorFilter(getResources().getColor(R.color.primary_purple));
            } else {
                etRegisterPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                btnTogglePasswordRegister.setColorFilter(getResources().getColor(R.color.text_muted));
            }
            etRegisterPassword.setSelection(etRegisterPassword.getText().length());
        });
    }

    /**
     * Set up buttons for switching between Login and Registration forms.
     */
    private void setupFormSwitching() {
        tvSwitchToRegister.setOnClickListener(v -> switchForm(true));
        tvSwitchToLogin.setOnClickListener(v -> switchForm(false));

        tvForgotPassword.setOnClickListener(v -> {
            // Subtle click animation
            tvForgotPassword.animate().scaleX(0.95f).scaleY(0.95f).setDuration(80).withEndAction(() -> {
                tvForgotPassword.animate().scaleX(1f).scaleY(1f).setDuration(80).start();
                Toast.makeText(MainActivity.this, "Tính năng khôi phục mật khẩu đang được phát triển!", Toast.LENGTH_SHORT).show();
            }).start();
        });
    }

    /**
     * Smoothly transitions the CardView height and slides forms horizontally.
     */
    private void switchForm(final boolean showRegister) {
        // Prepare Transition API for smooth layout re-indexing (height changes)
        TransitionManager.beginDelayedTransition(cardForm, new AutoTransition().setDuration(400));

        if (showRegister) {
            // Slide Login form out to the left
            layoutLogin.animate()
                    .translationX(-layoutLogin.getWidth())
                    .alpha(0f)
                    .setDuration(250)
                    .withEndAction(() -> {
                        layoutLogin.setVisibility(View.GONE);
                        layoutRegister.setVisibility(View.VISIBLE);

                        // Position Register form on the right and slide it to center
                        layoutRegister.setTranslationX(layoutRegister.getWidth());
                        layoutRegister.setAlpha(0f);
                        layoutRegister.animate()
                                .translationX(0f)
                                .alpha(1f)
                                .setDuration(250)
                                .start();
                    })
                    .start();
        } else {
            // Slide Register form out to the right
            layoutRegister.animate()
                    .translationX(layoutRegister.getWidth())
                    .alpha(0f)
                    .setDuration(250)
                    .withEndAction(() -> {
                        layoutRegister.setVisibility(View.GONE);
                        layoutLogin.setVisibility(View.VISIBLE);

                        // Position Login form on the left and slide it to center
                        layoutLogin.setTranslationX(-layoutLogin.getWidth());
                        layoutLogin.setAlpha(0f);
                        layoutLogin.animate()
                                .translationX(0f)
                                .alpha(1f)
                                .setDuration(250)
                                .start();
                    })
                    .start();
        }
    }

    /**
     * Set up submit actions for Login & Register forms with input checks and morphing button loader.
     */
    private void setupFormSubmissions() {
        btnLoginContainer.setOnClickListener(v -> performLoginSubmit());
        btnRegisterContainer.setOnClickListener(v -> performRegisterSubmit());
    }

    /**
     * Handle Login submission with Firebase connectivity.
     */
    private void performLoginSubmit() {
        if (isLoggingIn) return;

        String username = etLoginUsername.getText().toString().trim();
        String password = etLoginPassword.getText().toString().trim();

        Animation shakeAnim = AnimationUtils.loadAnimation(this, R.anim.shake);

        // Validate Inputs
        if (username.isEmpty()) {
            etLoginUsername.startAnimation(shakeAnim);
            Toast.makeText(this, "Vui lòng nhập tên đăng nhập!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.isEmpty()) {
            etLoginPassword.startAnimation(shakeAnim);
            Toast.makeText(this, "Vui lòng nhập mật khẩu!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Run morphing button loader logic synchronously to prevent race conditions
        isLoggingIn = true;
        tvLoginBtnText.animate().cancel();
        tvLoginBtnText.setVisibility(View.GONE);
        pbLoginLoading.animate().cancel();
        pbLoginLoading.setVisibility(View.VISIBLE);
        pbLoginLoading.setAlpha(1f);

        final int initialWidth = btnLoginContainer.getWidth();
        final int btnHeight = btnLoginContainer.getHeight();
        
        // Shrink button to circular shape
        animateButtonWidth(btnLoginContainer, btnHeight, 300, false);
        
        // Admin Bypass
        if (username.equals("admin") && password.equals("admin")) {
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                pbLoginLoading.setVisibility(View.GONE);
                ivLoginSuccess.setVisibility(View.VISIBLE);
                ivLoginSuccess.setScaleX(0f);
                ivLoginSuccess.setScaleY(0f);
                ivLoginSuccess.animate().scaleX(1.1f).scaleY(1.1f).setDuration(200).withEndAction(() -> {
                    ivLoginSuccess.animate().scaleX(1.0f).scaleY(1.0f).setDuration(100).start();
                }).start();
                Toast.makeText(MainActivity.this, "Chào mừng Admin!", Toast.LENGTH_SHORT).show();
                
                SessionManager session = new SessionManager(MainActivity.this);
                session.createLoginSession("admin", "Admin");
                
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    isLoggingIn = false;
                    Intent intent = new Intent(MainActivity.this, HomeActivity.class);
                    startActivity(intent);
                }, 1500);
            }, 500);
            return;
        }

        // Query Firebase Realtime Database to authenticate
        DatabaseReference usersRef = getUsersDatabaseReference();
        usersRef.orderByChild("username").equalTo(username).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                boolean isMatchFound = false;
                String userDisplayName = "";

                if (snapshot.exists()) {
                    for (DataSnapshot userSnap : snapshot.getChildren()) {
                        User user = userSnap.getValue(User.class);
                        if (user != null && password.equals(user.getPassword())) {
                            isMatchFound = true;
                            userDisplayName = user.getFullName();
                            break;
                        }
                    }
                }

                if (isMatchFound) {
                    final String displayName = userDisplayName;
                    
                    SessionManager session = new SessionManager(MainActivity.this);
                    session.createLoginSession(username, displayName);
                    
                    // Hide loader and show Checkmark success
                    pbLoginLoading.animate().alpha(0f).setDuration(150).withEndAction(() -> {
                        pbLoginLoading.setVisibility(View.GONE);
                        
                        ivLoginSuccess.setVisibility(View.VISIBLE);
                        ivLoginSuccess.setScaleX(0f);
                        ivLoginSuccess.setScaleY(0f);
                        ivLoginSuccess.animate().scaleX(1.1f).scaleY(1.1f).setDuration(200).withEndAction(() -> {
                            ivLoginSuccess.animate().scaleX(1.0f).scaleY(1.0f).setDuration(100).start();
                        }).start();
                    }).start();

                    Toast.makeText(MainActivity.this, "Chào mừng " + displayName + " quay trở lại!", Toast.LENGTH_SHORT).show();

                    // Delay before resetting layout and transitioning to HomeActivity
                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                        ivLoginSuccess.animate().alpha(0f).setDuration(150).withEndAction(() -> {
                            ivLoginSuccess.setVisibility(View.GONE);
                            ivLoginSuccess.setAlpha(1f);
                            tvLoginBtnText.setVisibility(View.VISIBLE);
                            tvLoginBtnText.setAlpha(1f);

                            animateButtonWidth(btnLoginContainer, initialWidth, 300, true);
                            isLoggingIn = false;

                            // Open HomeActivity
                            Intent intent = new Intent(MainActivity.this, HomeActivity.class);
                            startActivity(intent);
                        }).start();
                    }, 1800);
                } else {
                    // Password/Username mismatch - reset button immediately
                    resetLoginState(initialWidth, shakeAnim, "Sai tên đăng nhập hoặc mật khẩu!");
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                resetLoginState(initialWidth, shakeAnim, "Lỗi kết nối: " + error.getMessage());
            }

            private void resetLoginState(int initWidth, Animation shake, String errorMsg) {
                pbLoginLoading.animate().cancel();
                pbLoginLoading.setVisibility(View.GONE);
                tvLoginBtnText.animate().cancel();
                tvLoginBtnText.setVisibility(View.VISIBLE);
                tvLoginBtnText.setAlpha(1f);
                animateButtonWidth(btnLoginContainer, initWidth, 300, true);
                isLoggingIn = false;

                etLoginPassword.startAnimation(shake);
                Toast.makeText(MainActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Handle Register submission with Firebase connectivity.
     */
    private void performRegisterSubmit() {
        if (isRegistering) return;

        String name = etRegisterName.getText().toString().trim();
        String username = etRegisterUsername.getText().toString().trim();
        String password = etRegisterPassword.getText().toString().trim();

        Animation shakeAnim = AnimationUtils.loadAnimation(this, R.anim.shake);

        // Validate Inputs
        if (name.isEmpty()) {
            etRegisterName.startAnimation(shakeAnim);
            Toast.makeText(this, "Vui lòng nhập họ và tên!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (username.isEmpty()) {
            etRegisterUsername.startAnimation(shakeAnim);
            Toast.makeText(this, "Vui lòng nhập tên đăng nhập!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.isEmpty()) {
            etRegisterPassword.startAnimation(shakeAnim);
            Toast.makeText(this, "Vui lòng đặt mật khẩu!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Run morphing button loader logic synchronously
        isRegistering = true;
        tvRegisterBtnText.animate().cancel();
        tvRegisterBtnText.setVisibility(View.GONE);
        pbRegisterLoading.animate().cancel();
        pbRegisterLoading.setVisibility(View.VISIBLE);
        pbRegisterLoading.setAlpha(1f);

        final int initialWidth = btnRegisterContainer.getWidth();
        final int btnHeight = btnRegisterContainer.getHeight();

        // Shrink button to circular shape
        animateButtonWidth(btnRegisterContainer, btnHeight, 300, false);

        // Verify if username exists in Firebase Realtime Database, then write
        DatabaseReference usersRef = getUsersDatabaseReference();
        usersRef.orderByChild("username").equalTo(username).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // Username already taken!
                    pbRegisterLoading.animate().alpha(0f).setDuration(150).withEndAction(() -> {
                        pbRegisterLoading.setVisibility(View.GONE);
                        tvRegisterBtnText.setVisibility(View.VISIBLE);
                        tvRegisterBtnText.setAlpha(1f);
                        animateButtonWidth(btnRegisterContainer, initialWidth, 300, true);
                        isRegistering = false;

                        etRegisterUsername.startAnimation(shakeAnim);
                        Toast.makeText(MainActivity.this, "Tên đăng nhập này đã tồn tại!", Toast.LENGTH_SHORT).show();
                    }).start();
                } else {
                    // Available username, create new user entry
                    String userId = usersRef.push().getKey();
                    
                    // Basic placeholder check to format standard emails/phones
                    String email = username.contains("@") ? username : username + "@electro.com";
                    String phone = username.matches("\\d+") ? username : "0000000000";

                    User newUser = new User(name, email, phone, username, password);

                    if (userId != null) {
                        usersRef.child(userId).setValue(newUser).addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                // Show checkmark success
                                pbRegisterLoading.animate().alpha(0f).setDuration(150).withEndAction(() -> {
                                    pbRegisterLoading.setVisibility(View.GONE);
                                    
                                    ivRegisterSuccess.setVisibility(View.VISIBLE);
                                    ivRegisterSuccess.setScaleX(0f);
                                    ivRegisterSuccess.setScaleY(0f);
                                    ivRegisterSuccess.animate().scaleX(1.1f).scaleY(1.1f).setDuration(200).withEndAction(() -> {
                                        ivRegisterSuccess.animate().scaleX(1.0f).scaleY(1.0f).setDuration(100).start();
                                    }).start();
                                }).start();

                                Toast.makeText(MainActivity.this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show();

                                // Delay before switching form
                                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                                    ivRegisterSuccess.animate().alpha(0f).setDuration(150).withEndAction(() -> {
                                        ivRegisterSuccess.setVisibility(View.GONE);
                                        ivRegisterSuccess.setAlpha(1f);
                                        tvRegisterBtnText.setVisibility(View.VISIBLE);
                                        tvRegisterBtnText.setAlpha(1f);

                                        animateButtonWidth(btnRegisterContainer, initialWidth, 300, true);
                                        isRegistering = false;

                                        // Automatically transition back to login tab
                                        switchForm(false);
                                    }).start();
                                }, 1800);
                            } else {
                                resetRegisterState(initialWidth, "Đăng ký thất bại: " + task.getException().getMessage());
                            }
                        });
                    } else {
                        resetRegisterState(initialWidth, "Không thể khởi tạo mã User ID!");
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                resetRegisterState(initialWidth, "Lỗi kết nối Firebase: " + error.getMessage());
            }

            private void resetRegisterState(int initWidth, String errorMessage) {
                pbRegisterLoading.animate().cancel();
                pbRegisterLoading.setVisibility(View.GONE);
                tvRegisterBtnText.animate().cancel();
                tvRegisterBtnText.setVisibility(View.VISIBLE);
                tvRegisterBtnText.setAlpha(1f);
                animateButtonWidth(btnRegisterContainer, initWidth, 300, true);
                isRegistering = false;
                Toast.makeText(MainActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Morph button layout width.
     */
    private void animateButtonWidth(final View view, int targetWidth, int duration, final boolean restoreMatchParent) {
        int startWidth = view.getWidth();
        ValueAnimator animator = ValueAnimator.ofInt(startWidth, targetWidth);
        animator.addUpdateListener(animation -> {
            int val = (Integer) animation.getAnimatedValue();
            ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
            layoutParams.width = val;
            view.setLayoutParams(layoutParams);
        });
        
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (restoreMatchParent) {
                    ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
                    layoutParams.width = ViewGroup.LayoutParams.MATCH_PARENT;
                    view.setLayoutParams(layoutParams);
                }
            }
        });
        
        animator.setDuration(duration);
        animator.start();
    }

    /**
     * Bind click animations and callbacks to social logins.
     */
    private void setupSocialButtons() {
        btnGoogle.setOnClickListener(v -> {
            btnGoogle.animate().scaleX(0.9f).scaleY(0.9f).setDuration(100).withEndAction(() -> {
                btnGoogle.animate().scaleX(1.0f).scaleY(1.0f).setDuration(100).start();
                showGoogleSignInDialog();
            }).start();
        });

        btnFacebook.setOnClickListener(v -> {
            btnFacebook.animate().scaleX(0.9f).scaleY(0.9f).setDuration(100).withEndAction(() -> {
                btnFacebook.animate().scaleX(1.0f).scaleY(1.0f).setDuration(100).start();
                showFacebookLoginDialog();
            }).start();
        });

        btnApple.setOnClickListener(v -> {
            btnApple.animate().scaleX(0.9f).scaleY(0.9f).setDuration(100).withEndAction(() -> {
                btnApple.animate().scaleX(1.0f).scaleY(1.0f).setDuration(100).start();
                showAppleSignInDialog();
            }).start();
        });
    }

    private void showGoogleSignInDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_google_signin, null);
        dialog.setContentView(view);

        View account1 = view.findViewById(R.id.btn_google_account_1);
        View account2 = view.findViewById(R.id.btn_google_account_2);
        View useOther = view.findViewById(R.id.btn_google_use_other);

        account1.setOnClickListener(v -> {
            dialog.dismiss();
            simulateSocialLoginSuccess("Nguyễn Văn A");
        });

        account2.setOnClickListener(v -> {
            dialog.dismiss();
            simulateSocialLoginSuccess("Trần Thị B");
        });

        useOther.setOnClickListener(v -> {
            dialog.dismiss();
            Toast.makeText(this, "Chức năng đăng nhập bằng tài khoản khác đang được phát triển!", Toast.LENGTH_SHORT).show();
        });

        dialog.show();
    }

    private void showFacebookLoginDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_facebook_login, null);
        dialog.setContentView(view);

        Button btnContinue = view.findViewById(R.id.btn_facebook_continue);
        Button btnCancel = view.findViewById(R.id.btn_facebook_cancel);

        btnContinue.setOnClickListener(v -> {
            dialog.dismiss();
            simulateSocialLoginSuccess("Nguyễn Văn A");
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void showAppleSignInDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_apple_signin, null);
        dialog.setContentView(view);

        Button btnContinue = view.findViewById(R.id.btn_apple_continue);
        Button btnCancel = view.findViewById(R.id.btn_apple_cancel);
        LinearLayout layoutFaceIdScan = view.findViewById(R.id.layout_faceid_scan);
        ProgressBar pbFaceidSpinner = view.findViewById(R.id.pb_faceid_spinner);
        ImageView ivFaceidStatus = view.findViewById(R.id.iv_faceid_status);
        TextView tvFaceidStatusText = view.findViewById(R.id.tv_faceid_status_text);

        btnContinue.setOnClickListener(v -> {
            btnContinue.setVisibility(View.GONE);
            btnCancel.setVisibility(View.GONE);
            layoutFaceIdScan.setVisibility(View.VISIBLE);

            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                pbFaceidSpinner.setVisibility(View.GONE);
                ivFaceidStatus.setImageResource(android.R.drawable.checkbox_on_background);
                ivFaceidStatus.setColorFilter(getResources().getColor(R.color.success_green));
                tvFaceidStatusText.setText("Xác thực Face ID thành công!");
                tvFaceidStatusText.setTextColor(getResources().getColor(R.color.success_green));

                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    dialog.dismiss();
                    simulateSocialLoginSuccess("Electro Admin");
                }, 800);
            }, 1500);
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void simulateSocialLoginSuccess(final String displayName) {
        if (isLoggingIn) return;
        isLoggingIn = true;

        tvLoginBtnText.animate().alpha(0f).setDuration(150).withEndAction(() -> {
            tvLoginBtnText.setVisibility(View.GONE);
            pbLoginLoading.setVisibility(View.VISIBLE);
            pbLoginLoading.setAlpha(0f);
            pbLoginLoading.animate().alpha(1f).setDuration(150).start();
        }).start();

        final int initialWidth = btnLoginContainer.getWidth();
        final int btnHeight = btnLoginContainer.getHeight();
        
        animateButtonWidth(btnLoginContainer, btnHeight, 300, false);

        SessionManager session = new SessionManager(MainActivity.this);
        session.createLoginSession("social_user", displayName);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            pbLoginLoading.animate().alpha(0f).setDuration(150).withEndAction(() -> {
                pbLoginLoading.setVisibility(View.GONE);
                
                ivLoginSuccess.setVisibility(View.VISIBLE);
                ivLoginSuccess.setScaleX(0f);
                ivLoginSuccess.setScaleY(0f);
                ivLoginSuccess.animate().scaleX(1.1f).scaleY(1.1f).setDuration(200).withEndAction(() -> {
                    ivLoginSuccess.animate().scaleX(1.0f).scaleY(1.0f).setDuration(100).start();
                }).start();
            }).start();

            Toast.makeText(MainActivity.this, "Đăng nhập mạng xã hội thành công! Chào mừng " + displayName + "!", Toast.LENGTH_SHORT).show();

            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                ivLoginSuccess.animate().alpha(0f).setDuration(150).withEndAction(() -> {
                    ivLoginSuccess.setVisibility(View.GONE);
                    ivLoginSuccess.setAlpha(1f);
                    tvLoginBtnText.setVisibility(View.VISIBLE);
                    tvLoginBtnText.setAlpha(1f);

                    animateButtonWidth(btnLoginContainer, initialWidth, 300, true);
                    isLoggingIn = false;

                    // Open HomeActivity
                    Intent intent = new Intent(MainActivity.this, HomeActivity.class);
                    startActivity(intent);
                }).start();
            }, 1800);
        }, 1500);
    }
}