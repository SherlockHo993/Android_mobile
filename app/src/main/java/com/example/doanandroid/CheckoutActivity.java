package com.example.doanandroid;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.Map;

public class CheckoutActivity extends AppCompatActivity {

    private ImageView btnBack;
    private RecyclerView rvCheckoutItems;
    private TextView tvFinalPrice, tvDeliveryAddress, btnChangeAddress;
    private MaterialButton btnPlaceOrder;
    private RadioGroup rgPaymentMethods;
    
    private String currentName = "Nguyễn Văn A";
    private String currentPhone = "0912345678";
    private String currentAddress = "123 Đường Số 1, Quận 1, TP. Hồ Chí Minh";
    private long finalPrice = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        btnBack = findViewById(R.id.btn_back);
        rvCheckoutItems = findViewById(R.id.rv_checkout_items);
        tvFinalPrice = findViewById(R.id.tv_final_price);
        tvDeliveryAddress = findViewById(R.id.tv_delivery_address);
        btnChangeAddress = findViewById(R.id.btn_change_address);
        btnPlaceOrder = findViewById(R.id.btn_place_order);
        rgPaymentMethods = findViewById(R.id.rg_payment_methods);

        btnBack.setOnClickListener(v -> finish());
        
        updateAddressText();

        rvCheckoutItems.setLayoutManager(new LinearLayoutManager(this));
        CheckoutAdapter adapter = new CheckoutAdapter(CartManager.getInstance().getCartItems());
        rvCheckoutItems.setAdapter(adapter);

        long total = CartManager.getInstance().getTotalPrice();
        long shippingFee = total > 0 ? 30000 : 0; // Giả sử phí ship
        finalPrice = total + shippingFee;
        
        DecimalFormat formatter = new DecimalFormat("###,###,###");
        tvFinalPrice.setText(formatter.format(finalPrice) + " đ");

        // Pulse Animation for Place Order Button
        ObjectAnimator scaleDown = ObjectAnimator.ofPropertyValuesHolder(
                btnPlaceOrder,
                PropertyValuesHolder.ofFloat("scaleX", 1.0f, 1.05f, 1.0f),
                PropertyValuesHolder.ofFloat("scaleY", 1.0f, 1.05f, 1.0f)
        );
        scaleDown.setDuration(1500);
        scaleDown.setRepeatCount(ObjectAnimator.INFINITE);
        scaleDown.start();

        btnChangeAddress.setOnClickListener(v -> showEditAddressDialog());

        btnPlaceOrder.setOnClickListener(v -> {
            if (CartManager.getInstance().getCartItems().isEmpty()) {
                Toast.makeText(this, "Không có sản phẩm nào để thanh toán", Toast.LENGTH_SHORT).show();
                return;
            }
            showConfirmOrderDialog();
        });
    }
    
    private void updateAddressText() {
        String formatted = currentName + " | (+84) " + currentPhone + "\n" + currentAddress;
        tvDeliveryAddress.setText(formatted);
        tvDeliveryAddress.setAlpha(0f);
        tvDeliveryAddress.animate().alpha(1f).setDuration(300).start();
    }

    private void showEditAddressDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        dialog.setContentView(R.layout.dialog_edit_address);

        TextInputEditText etName = dialog.findViewById(R.id.et_name);
        TextInputEditText etPhone = dialog.findViewById(R.id.et_phone);
        TextInputEditText etAddress = dialog.findViewById(R.id.et_address);
        MaterialButton btnSave = dialog.findViewById(R.id.btn_save_address);

        if (etName != null) etName.setText(currentName);
        if (etPhone != null) etPhone.setText(currentPhone);
        if (etAddress != null) etAddress.setText(currentAddress);

        btnSave.setOnClickListener(v -> {
            if (etName.getText() != null) currentName = etName.getText().toString();
            if (etPhone.getText() != null) currentPhone = etPhone.getText().toString();
            if (etAddress.getText() != null) currentAddress = etAddress.getText().toString();
            
            updateAddressText();
            dialog.dismiss();
        });

        dialog.show();
    }

    private void showConfirmOrderDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        dialog.setContentView(R.layout.dialog_confirm_order);

        TextView tvConfirmAddress = dialog.findViewById(R.id.tv_confirm_address);
        TextView tvConfirmPayment = dialog.findViewById(R.id.tv_confirm_payment);
        TextView tvConfirmTotal = dialog.findViewById(R.id.tv_confirm_total);
        MaterialButton btnConfirm = dialog.findViewById(R.id.btn_confirm_order);

        if (tvConfirmAddress != null) tvConfirmAddress.setText(currentName + " - " + currentAddress);
        
        int selectedMethodId = rgPaymentMethods.getCheckedRadioButtonId();
        String[] paymentMethodText = {""};
        if (selectedMethodId != -1) {
            RadioButton rbMethod = findViewById(selectedMethodId);
            if (tvConfirmPayment != null) {
                paymentMethodText[0] = rbMethod.getText().toString();
                tvConfirmPayment.setText(paymentMethodText[0]);
            }
        }

        DecimalFormat formatter = new DecimalFormat("###,###,###");
        if (tvConfirmTotal != null) tvConfirmTotal.setText(formatter.format(finalPrice) + " đ");

        btnConfirm.setOnClickListener(v -> {
            dialog.dismiss();
            
            // Push to Firebase
            SessionManager session = new SessionManager(this);
            String username = session.getUsername();
            if (!username.equals("guest")) {
                DatabaseReference ordersRef = FirebaseDatabase.getInstance("https://doanandroid-84166-default-rtdb.asia-southeast1.firebasedatabase.app")
                        .getReference("orders").child(username);
                String orderId = ordersRef.push().getKey();
                if (orderId != null) {
                    Map<String, Object> orderData = new HashMap<>();
                    orderData.put("id", orderId);
                    orderData.put("name", currentName);
                    orderData.put("phone", currentPhone);
                    orderData.put("address", currentAddress);
                    orderData.put("totalPrice", finalPrice);
                    orderData.put("paymentMethod", paymentMethodText[0]);
                    orderData.put("date", new java.util.Date().toString());
                    orderData.put("items", CartManager.getInstance().getCartItems());
                    
                    ordersRef.child(orderId).setValue(orderData);
                }
            }

            CartManager.getInstance().clearCart(this);
            Intent intent = new Intent(this, OrderSuccessActivity.class);
            startActivity(intent);
            finish();
        });

        dialog.show();
    }
}
