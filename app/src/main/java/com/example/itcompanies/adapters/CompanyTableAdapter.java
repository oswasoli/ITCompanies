package com.example.itcompanies.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.itcompanies.R;
import com.example.itcompanies.dao.CompanyDao;
import com.example.itcompanies.models.Company;

import java.util.List;

public class CompanyTableAdapter extends RecyclerView.Adapter<CompanyTableAdapter.ViewHolder> {

    private Context context;
    private List<Company> companies;
    private CompanyDao companyDao;
    private OnCompanyClickListener listener;

    public interface OnCompanyClickListener {
        void onCompanyClick(Company company);
        void onApproveClick(Company company);
        void onRejectClick(Company company);
    }

    public CompanyTableAdapter(Context context, List<Company> companies) {
        this.context = context;
        this.companies = companies;
        this.companyDao = new CompanyDao(context);
    }

    public void setOnCompanyClickListener(OnCompanyClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_company_table, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Company company = companies.get(position);

        // VÉRIFIER SI LES TEXTVIEWS SONT NULL
        if (holder.txtCompanyName != null) {
            holder.txtCompanyName.setText(company.getName());
        }

        if (holder.txtCompanyServices != null) {
            String services = company.getServices();
            if (services != null && services.length() > 50) {
                services = services.substring(0, 47) + "...";
            }
            holder.txtCompanyServices.setText(services != null ? services : "Aucun service");
        }

        if (holder.txtCompanyContact != null) {
            holder.txtCompanyContact.setText(company.getEmail() != null ? company.getEmail() : "N/A");
        }

        if (holder.txtCompanyPhone != null) {
            holder.txtCompanyPhone.setText(company.getPhone() != null ? company.getPhone() : "N/A");
        }

        if (holder.txtCompanyStatus != null) {
            String status = company.getStatus();
            if (status == null || status.isEmpty()) {
                status = "pending";
            }

            holder.txtCompanyStatus.setText(getStatusText(status));

            // Appliquer le bon background
            switch (status.toLowerCase()) {
                case "accepted":
                case "acceptée":
                    holder.txtCompanyStatus.setBackgroundResource(R.drawable.stats_accepted_bg);
                    break;
                case "rejected":
                case "rejetée":
                    holder.txtCompanyStatus.setBackgroundResource(R.drawable.bg_status_rejected);
                    break;
                case "pending":
                case "en attente":
                default:
                    holder.txtCompanyStatus.setBackgroundResource(R.drawable.stats_pending_bg);
            }
        }

        // Charger le logo
        if (holder.imgLogoMini != null && company.getLogo() != null && !company.getLogo().isEmpty()) {
            try {
                Glide.with(context)
                        .load(company.getLogo())
                        .placeholder(R.drawable.placeholder)
                        .centerCrop()
                        .into(holder.imgLogoMini);
            } catch (Exception e) {
                holder.imgLogoMini.setImageResource(R.drawable.placeholder);
            }
        } else if (holder.imgLogoMini != null) {
            holder.imgLogoMini.setImageResource(R.drawable.placeholder);
        }

        // Clic sur l'item
        if (holder.itemView != null) {
            holder.itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCompanyClick(company);
                }
            });
        }

        // Bouton Accepter
        /*if (holder.btnApprove != null) {
            holder.btnApprove.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onApproveClick(company);
                }
            });
        }

        // Bouton Rejeter
        if (holder.btnReject != null) {
            holder.btnReject.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onRejectClick(company);
                }
            });
        }*/



        // Bouton Accepter
        if (holder.btnApprove != null) {
            holder.btnApprove.setOnClickListener(v -> {
                // Envoyer l'email d'acceptation
                sendStatusEmail(company, "accepted");

                // Mettre à jour le statut
                company.setStatus("accepted");
                companyDao.update(company);

                if (listener != null) {
                    listener.onApproveClick(company);
                }

                Toast.makeText(context, "Entreprise acceptée et email envoyé", Toast.LENGTH_SHORT).show();
            });
        }

// Bouton Rejeter
        if (holder.btnReject != null) {
            holder.btnReject.setOnClickListener(v -> {
                // Envoyer l'email de refus
                sendStatusEmail(company, "rejected");

                // Mettre à jour le statut
                company.setStatus("rejected");
                companyDao.update(company);

                if (listener != null) {
                    listener.onRejectClick(company);
                }

                Toast.makeText(context, "Entreprise rejetée et email envoyé", Toast.LENGTH_SHORT).show();
            });
        }
    }

    @Override
    public int getItemCount() {
        return companies != null ? companies.size() : 0;
    }

    public void updateList(List<Company> newCompanies) {
        if (companies != null) {
            companies.clear();
            if (newCompanies != null) {
                companies.addAll(newCompanies);
            }
            notifyDataSetChanged();
        }
    }

    private String getStatusText(String status) {
        if (status == null) return "En attente";

        switch (status.toLowerCase()) {
            case "accepted":
            case "acceptée":
                return "Acceptée";
            case "rejected":
            case "rejetée":
                return "Rejetée";
            case "pending":
            case "en attente":
                return "En attente";
            default:
                return "En attente";
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgLogoMini;
        TextView txtCompanyName, txtCompanyServices, txtCompanyStatus, txtCompanyContact, txtCompanyPhone;
        ImageView btnApprove, btnReject;

        ViewHolder(@NonNull View itemView) {
            super(itemView);

            // Initialiser TOUS les views avec vérification
            imgLogoMini = itemView.findViewById(R.id.imgLogoMini);
            txtCompanyName = itemView.findViewById(R.id.txtCompanyName);
          //  txtCompanyServices = itemView.findViewById(R.id.txtCompanyServices);
            txtCompanyStatus = itemView.findViewById(R.id.txtCompanyStatus);
            txtCompanyContact = itemView.findViewById(R.id.txtCompanyContact);
            txtCompanyPhone = itemView.findViewById(R.id.txtCompanyPhone);
            btnApprove = itemView.findViewById(R.id.btnApprove);
            btnReject = itemView.findViewById(R.id.btnReject);

            // Debug log
            if (txtCompanyName == null) {
                System.out.println("ERROR: txtCompanyName is null!");
            }
            if (txtCompanyServices == null) {
                System.out.println("ERROR: txtCompanyServices is null!");
            }
            if (txtCompanyContact == null) {
                System.out.println("ERROR: txtCompanyContact is null!");
            }
            if (txtCompanyPhone == null) {
                System.out.println("ERROR: txtCompanyPhone is null!");
            }
            if (txtCompanyStatus == null) {
                System.out.println("ERROR: txtCompanyStatus is null!");
            }
        }
    }


    private void sendStatusEmail(Company company, String newStatus) {
        String toEmail = company.getEmail();
        String companyName = company.getName();

        if (toEmail == null || toEmail.isEmpty()) {
            Toast.makeText(context, "Email non disponible pour " + companyName, Toast.LENGTH_SHORT).show();
            return;
        }

        String subject;
        String message;

        if (newStatus.equals("accepted")) {
            subject = "🎉 Félicitations ! Votre entreprise a été acceptée";
            message = "Bonjour,\n\n" +
                    "Nous sommes heureux de vous informer que votre entreprise \"" + companyName + "\" " +
                    "a été acceptée dans notre annuaire IT Sfax.\n\n" +
                    "Vous pouvez maintenant profiter de toutes les fonctionnalités de notre plateforme.\n\n" +
                    "Cordialement,\nL'équipe Sfax IT CompanyDao";
        } else {
            subject = " Mise à jour concernant votre entreprise";
            message = "Bonjour,\n\n" +
                    "Nous vous informons que votre demande d'inscription pour l'entreprise \"" + companyName + "\" " +
                    "n'a pas été retenue pour le moment.\n\n" +
                    "Pour plus d'informations, n'hésitez pas à nous contacter.\n\n" +
                    "Cordialement,\nL'équipe Sfax IT CompanyDao";
        }

        // Créer l'intent email
        Intent emailIntent = new Intent(Intent.ACTION_SEND);
        emailIntent.setType("message/rfc822");
        emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{toEmail});
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, subject);
        emailIntent.putExtra(Intent.EXTRA_TEXT, message);

        try {
            context.startActivity(Intent.createChooser(emailIntent, "Envoyer l'email via :"));
        } catch (android.content.ActivityNotFoundException ex) {
            Toast.makeText(context, "Aucune application email installée", Toast.LENGTH_SHORT).show();
        }
    }
}