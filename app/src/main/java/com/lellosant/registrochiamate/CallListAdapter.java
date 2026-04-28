package com.lellosant.registrochiamate;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.provider.CallLog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CallListAdapter extends RecyclerView.Adapter<CallListAdapter.CallViewHolder> {

    private List<CallRecord> callList;

    public CallListAdapter(List<CallRecord> callList) {
        this.callList = callList;
    }

    public void updateData(List<CallRecord> newCallList) {
        this.callList = newCallList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CallViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_call, parent, false);
        return new CallViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CallViewHolder holder, int position) {
        CallRecord record = callList.get(position);

        String displayName = (record.getName() != null && !record.getName().isEmpty()) ? record.getName() : record.getNumber();
        holder.tvNameNumber.setText(displayName);

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        holder.tvDateTime.setText(sdf.format(new Date(record.getDate())));

        int totalSeconds = record.getDuration();
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        
        if (minutes > 0) {
            holder.tvDuration.setText("Durata: " + minutes + " min " + seconds + " sec");
        } else {
            holder.tvDuration.setText("Durata: " + seconds + " sec");
        }

        int type = record.getType();
        if (type == CallLog.Calls.INCOMING_TYPE) {
            holder.imgCallType.setImageResource(android.R.drawable.sym_call_incoming);
            holder.imgCallType.setColorFilter(Color.parseColor("#4CAF50")); // Green
        } else if (type == CallLog.Calls.OUTGOING_TYPE) {
            holder.imgCallType.setImageResource(android.R.drawable.sym_call_outgoing);
            holder.imgCallType.setColorFilter(Color.parseColor("#2196F3")); // Blue
        } else if (type == CallLog.Calls.MISSED_TYPE) {
            holder.imgCallType.setImageResource(android.R.drawable.sym_call_missed);
            holder.imgCallType.setColorFilter(Color.parseColor("#F44336")); // Red
        } else {
            holder.imgCallType.setImageResource(android.R.drawable.sym_call_incoming);
            holder.imgCallType.setColorFilter(Color.parseColor("#9E9E9E")); // Grey
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:" + record.getNumber()));
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return callList != null ? callList.size() : 0;
    }

    static class CallViewHolder extends RecyclerView.ViewHolder {
        ImageView imgCallType;
        TextView tvNameNumber;
        TextView tvDateTime;
        TextView tvDuration;

        public CallViewHolder(@NonNull View itemView) {
            super(itemView);
            imgCallType = itemView.findViewById(R.id.imgCallType);
            tvNameNumber = itemView.findViewById(R.id.tvNameNumber);
            tvDateTime = itemView.findViewById(R.id.tvDateTime);
            tvDuration = itemView.findViewById(R.id.tvDuration);
        }
    }
}
