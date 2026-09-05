package runova.com;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

/**
 * Adapter for calendar date grid.
 * Displays 14 dates (2 weeks) in a 7-column grid layout.
 */
public class CalendarAdapter extends RecyclerView.Adapter<CalendarAdapter.ViewHolder> {
    
    private List<CalendarDate> dates;
    
    public CalendarAdapter(List<CalendarDate> dates) {
        this.dates = dates;
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_calendar_date, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CalendarDate date = dates.get(position);
        holder.tvDate.setText(String.valueOf(date.day));

        if (date.isToday) {
            holder.tvDate.setBackgroundResource(R.drawable.bg_calendar_selected);
            holder.tvDate.setTypeface(null, android.graphics.Typeface.BOLD);
            holder.tvDate.setTextColor(0xFFFFFFFF);
        } else {
            holder.tvDate.setBackground(null);
            holder.tvDate.setTypeface(null, android.graphics.Typeface.NORMAL);
            holder.tvDate.setTextColor(0xFFFFFFFF);
        }
    }
    
    @Override
    public int getItemCount() {
        return dates.size();
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate;
        
        ViewHolder(View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvDate);
        }
    }
}
