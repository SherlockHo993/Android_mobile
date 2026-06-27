package com.example.doanandroid;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.text.DecimalFormat;
import java.util.List;

public class CheckoutAdapter extends RecyclerView.Adapter<CheckoutAdapter.CheckoutViewHolder> {

    private List<CartItem> cartItems;

    public CheckoutAdapter(List<CartItem> cartItems) {
        this.cartItems = cartItems;
    }

    @NonNull
    @Override
    public CheckoutViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_checkout, parent, false);
        return new CheckoutViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CheckoutViewHolder holder, int position) {
        CartItem item = cartItems.get(position);
        Product product = item.getProduct();

        holder.tvTitle.setText(product.getTitle());
        
        DecimalFormat formatter = new DecimalFormat("###,###,###");
        holder.tvPrice.setText(formatter.format(product.getPrice()) + " đ");
        holder.tvQuantity.setText("x" + item.getQuantity());

        // Load image locally
        int imageId = holder.itemView.getContext().getResources().getIdentifier(
                product.getImage(), "drawable", holder.itemView.getContext().getPackageName());
        if (imageId != 0) {
            Glide.with(holder.itemView.getContext())
                 .load(imageId)
                 .placeholder(R.color.card_bg)
                 .into(holder.ivImage);
        } else {
            Glide.with(holder.itemView.getContext())
                 .load(R.drawable.ic_image)
                 .placeholder(R.color.card_bg)
                 .into(holder.ivImage);
        }
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    static class CheckoutViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvTitle, tvPrice, tvQuantity;

        public CheckoutViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.iv_checkout_item);
            tvTitle = itemView.findViewById(R.id.tv_checkout_item_title);
            tvPrice = itemView.findViewById(R.id.tv_checkout_item_price);
            tvQuantity = itemView.findViewById(R.id.tv_checkout_item_quantity);
        }
    }
}
