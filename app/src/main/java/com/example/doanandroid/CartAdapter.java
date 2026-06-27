package com.example.doanandroid;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.text.DecimalFormat;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private List<CartItem> cartItems;
    private OnCartChangeListener listener;

    public interface OnCartChangeListener {
        void onCartChanged();
    }

    public CartAdapter(List<CartItem> cartItems, OnCartChangeListener listener) {
        this.cartItems = cartItems;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem item = cartItems.get(position);
        Product product = item.getProduct();

        holder.tvTitle.setText(product.getTitle());
        
        DecimalFormat formatter = new DecimalFormat("###,###,###");
        holder.tvPrice.setText(formatter.format(product.getPrice()) + " đ");
        holder.tvQuantity.setText(String.valueOf(item.getQuantity()));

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

        // Actions
        holder.btnPlus.setOnClickListener(v -> {
            CartManager.getInstance().updateQuantity(holder.itemView.getContext(), product.getId(), 1);
            notifyItemChanged(position);
            listener.onCartChanged();
        });

        holder.btnMinus.setOnClickListener(v -> {
            CartManager.getInstance().updateQuantity(holder.itemView.getContext(), product.getId(), -1);
            if (item.getQuantity() <= 0) {
                notifyItemRemoved(position);
                notifyItemRangeChanged(position, cartItems.size());
            } else {
                notifyItemChanged(position);
            }
            listener.onCartChanged();
        });

        holder.btnDelete.setOnClickListener(v -> {
            CartManager.getInstance().removeItem(holder.itemView.getContext(), product.getId());
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, cartItems.size());
            listener.onCartChanged();
        });
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    static class CartViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvTitle, tvPrice, tvQuantity;
        ImageButton btnMinus, btnPlus, btnDelete;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.iv_cart_item);
            tvTitle = itemView.findViewById(R.id.tv_cart_item_title);
            tvPrice = itemView.findViewById(R.id.tv_cart_item_price);
            tvQuantity = itemView.findViewById(R.id.tv_quantity);
            btnMinus = itemView.findViewById(R.id.btn_minus);
            btnPlus = itemView.findViewById(R.id.btn_plus);
            btnDelete = itemView.findViewById(R.id.btn_delete);
        }
    }
}
