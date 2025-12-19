package com.example.itcompanies.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.itcompanies.R;
import com.example.itcompanies.models.Offer;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class OfferAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public static final int MODE_COMPANY = 1;
    public static final int MODE_USER = 2;

    public interface OnItemClickListener {
        void onEditClick(Offer offer);
        void onDeleteClick(Offer offer, int position);
    }

    public interface OnItemClickUserListener {
        void onViewClick(Offer offer);
    }

    private final Context context;
    private final List<Offer> offerList;
    private final int mode;
    private final OnItemClickListener listener;
    private final OnItemClickUserListener userListener;

    public OfferAdapter(
            Context context,
            List<Offer> offerList,
            int mode,
            OnItemClickListener listener,
            OnItemClickUserListener userListener
    ) {
        this.context = context;
        this.offerList = offerList;
        this.mode = mode;
        this.listener = listener;
        this.userListener = userListener;
    }

    @Override
    public int getItemViewType(int position) {
        return mode;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);
        if (viewType == MODE_COMPANY) {
            return new CompanyViewHolder(inflater.inflate(R.layout.item_job_offer, parent, false));
        } else {
            return new UserViewHolder(inflater.inflate(R.layout.offer_item, parent, false));
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Offer offer = offerList.get(position);

        if (holder instanceof CompanyViewHolder) {
            CompanyViewHolder h = (CompanyViewHolder) holder;
            h.tvJobTitle.setText(offer.getTitle());
            h.tvJobType.setText(offer.getContractType());
            h.tvJobLocation.setText(offer.getLocation());
            if (listener != null) {
                h.btnEdit.setOnClickListener(v -> listener.onEditClick(offer));
                h.btnDelete.setOnClickListener(v -> listener.onDeleteClick(offer, position));
            }
        }else if (holder instanceof UserViewHolder) {
            UserViewHolder h = (UserViewHolder) holder;

            h.txtOfferTitle.setText(offer.getTitle());
            h.txtCompanyName.setText(offer.getCompanyName());
            h.txtOfferDesc.setText(offer.getDescription());

            Glide.with(context)
                    .load(offer.getCompanyLogo() != null && !offer.getCompanyLogo().isEmpty()
                            ? offer.getCompanyLogo()
                            : R.drawable.placeholder)
                    .placeholder(R.drawable.placeholder)
                    .into(h.imgCompanyLogo);

            // ===== CLIC SUR BOUTON "CONSULTER" =====
            h.btnConsultOffer.setOnClickListener(v -> {
                if (userListener != null) {
                    userListener.onViewClick(offer);
                }
            });
        }

    }

    @Override
    public int getItemCount() {
        return offerList != null ? offerList.size() : 0;
    }

    static class CompanyViewHolder extends RecyclerView.ViewHolder {
        TextView tvJobTitle, tvJobType, tvJobLocation;
        MaterialButton btnEdit, btnDelete;

        CompanyViewHolder(@NonNull View itemView) {
            super(itemView);
            tvJobTitle = itemView.findViewById(R.id.tvJobTitle);
            tvJobType = itemView.findViewById(R.id.tvJobType);
            tvJobLocation = itemView.findViewById(R.id.tvJobLocation);
            btnEdit = itemView.findViewById(R.id.btnEditOffer);
            btnDelete = itemView.findViewById(R.id.btnDeleteOffer);
        }
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        ImageView imgCompanyLogo;
        TextView txtOfferTitle, txtCompanyName, txtOfferDesc;
        Button btnConsultOffer; // <-- ajout

        UserViewHolder(@NonNull View itemView) {
            super(itemView);
            imgCompanyLogo = itemView.findViewById(R.id.imgCompanyLogo);
            txtOfferTitle = itemView.findViewById(R.id.txtOfferTitle);
            txtCompanyName = itemView.findViewById(R.id.txtCompanyName);
            txtOfferDesc = itemView.findViewById(R.id.txtOfferDesc);
            btnConsultOffer = itemView.findViewById(R.id.btnConsultOffer); // <-- bind
        }
    }

}


/*

public class OfferAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    // ===== MODES =====
    public static final int MODE_COMPANY = 1; // entreprise (edit/delete)
    public static final int MODE_USER = 2;    // user normal (consultation)

    // ===== INTERFACES =====
    // Pour entreprise
    public interface OnItemClickListener {
        void onEditClick(Offer offer);
        void onDeleteClick(Offer offer, int position);
    }

    // Pour utilisateur normal (clic consulter)
    public interface OnItemClickUserListener {
        void onViewClick(Offer offer);
    }

    private final Context context;
    private final List<Offer> offerList;
    private final String companyLogo;
    private final int mode;
    private final OnItemClickListener listener;
    private final OnItemClickUserListener userListener; // <-- ajout

    // ===== CONSTRUCTEUR UNIQUE =====
    public OfferAdapter(
            Context context,
            List<Offer> offerList,
            String companyLogo,
            int mode,
            OnItemClickListener listener,
            OnItemClickUserListener userListener // <-- ajout
    ) {
        this.context = context;
        this.offerList = offerList;
        this.companyLogo = (companyLogo != null) ? companyLogo : "";
        this.mode = mode;
        this.listener = listener;
        this.userListener = userListener; // <-- sauvegarde
    }

    @Override
    public int getItemViewType(int position) {
        return mode;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);

        if (viewType == MODE_COMPANY) {
            View view = inflater.inflate(R.layout.item_job_offer, parent, false);
            return new CompanyViewHolder(view);
        } else {
            View view = inflater.inflate(R.layout.offer_item, parent, false);
            return new UserViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Offer offer = offerList.get(position);

        if (holder instanceof CompanyViewHolder) {
            CompanyViewHolder h = (CompanyViewHolder) holder;

            h.tvJobTitle.setText(offer.getTitle());
            h.tvJobType.setText(offer.getContractType());
            h.tvJobLocation.setText(offer.getLocation());

            if (listener != null) {
                h.btnEdit.setOnClickListener(v -> listener.onEditClick(offer));
                h.btnDelete.setOnClickListener(v -> listener.onDeleteClick(offer, position));
            }
        } else if (holder instanceof UserViewHolder) {
            UserViewHolder h = (UserViewHolder) holder;

            h.txtOfferTitle.setText(offer.getTitle());
            h.txtCompanyName.setText(offer.getCompanyName());
            h.txtOfferDesc.setText(offer.getDescription());

            Glide.with(context)
                    .load(
                            offer.getCompanyLogo() != null && !offer.getCompanyLogo().isEmpty()
                                    ? offer.getCompanyLogo()
                                    : R.drawable.placeholder
                    )
                    .placeholder(R.drawable.placeholder)
                    .into(h.imgCompanyLogo);

            // ===== CLIC POUR CONSULTER =====
            h.itemView.setOnClickListener(v -> {
                if (userListener != null) {
                    userListener.onViewClick(offer);
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return (offerList != null) ? offerList.size() : 0;
    }

    // ===== VIEW HOLDER ENTREPRISE =====
    static class CompanyViewHolder extends RecyclerView.ViewHolder {
        TextView tvJobTitle, tvJobType, tvJobLocation;
        MaterialButton btnEdit, btnDelete;

        CompanyViewHolder(@NonNull View itemView) {
            super(itemView);
            tvJobTitle = itemView.findViewById(R.id.tvJobTitle);
            tvJobType = itemView.findViewById(R.id.tvJobType);
            tvJobLocation = itemView.findViewById(R.id.tvJobLocation);
            btnEdit = itemView.findViewById(R.id.btnEditOffer);
            btnDelete = itemView.findViewById(R.id.btnDeleteOffer);
        }
    }

    // ===== VIEW HOLDER USER =====
    static class UserViewHolder extends RecyclerView.ViewHolder {
        ImageView imgCompanyLogo;
        TextView txtOfferTitle, txtCompanyName, txtOfferDesc;

        UserViewHolder(@NonNull View itemView) {
            super(itemView);
            imgCompanyLogo = itemView.findViewById(R.id.imgCompanyLogo);
            txtOfferTitle = itemView.findViewById(R.id.txtOfferTitle);
            txtCompanyName = itemView.findViewById(R.id.txtCompanyName);
            txtOfferDesc = itemView.findViewById(R.id.txtOfferDesc);
        }
    }
}
*/