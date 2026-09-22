package runova.com;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import runova.com.data.model.TaskStatus;
import runova.com.data.model.TaskType;
import runova.com.data.model.TaskWithLog;
import runova.com.util.TaskIcon_v1;
import runova.com.util.TaskTimeUtils_v1;

/**
 * V2 - Adapter for history task list with date headers
 * Shows past tasks grouped by date with status badges
 * 
 * @version 2.0
 */
public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {
    
    private List<TaskWithLog> tasks;
    private Context context;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, MMM d", Locale.ENGLISH);
    
    public HistoryAdapter(Context context) {
        this.context = context;
        this.tasks = new ArrayList<>();
    }
    
    public void setTasks(List<TaskWithLog> tasks) {
        this.tasks = tasks;
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_history_task, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TaskWithLog task = tasks.get(position);
        
        // Show date header only if different from previous task
        if (position == 0 || !isSameDate(task.date, tasks.get(position - 1).date)) {
            holder.tvDateHeader.setText(dateFormat.format(task.date));
            holder.tvDateHeader.setVisibility(View.VISIBLE);
        } else {
            holder.tvDateHeader.setVisibility(View.GONE);
        }
        
        // Set task info
        holder.tvTaskName.setText(task.taskName);
        
        String details = TaskTimeUtils_v1.formatForDisplay(task.scheduledTime);
        if (task.durationMinutes > 0) {
            details += " \u2022 " + task.durationMinutes + " min";
        }
        holder.tvTaskDetails.setText(details);

        // Set icon
        holder.ivTaskIcon.setImageResource(TaskIcon_v1.forType(task.type));
        
        // Set status badge
        switch (task.status) {
            case FINISHED:
                holder.tvStatusBadge.setText("✓");
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_status_completed);
                break;
            case MISSED:
                holder.tvStatusBadge.setText("✗");
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_status_missed);
                break;
            case PENDING:
                holder.tvStatusBadge.setText("○");
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_status_pending);
                break;
        }
    }
    
    @Override
    public int getItemCount() {
        return tasks.size();
    }
    
    private boolean isSameDate(Date date1, Date date2) {
        SimpleDateFormat fmt = new SimpleDateFormat("yyyyMMdd", Locale.ENGLISH);
        return fmt.format(date1).equals(fmt.format(date2));
    }
    
    private int getIconForTaskType(TaskType type) {
        return TaskIcon_v1.forType(type);
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDateHeader;
        ImageView ivTaskIcon;
        TextView tvTaskName;
        TextView tvTaskDetails;
        TextView tvStatusBadge;
        
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDateHeader = itemView.findViewById(R.id.tvDateHeader);
            ivTaskIcon = itemView.findViewById(R.id.ivTaskIcon);
            tvTaskName = itemView.findViewById(R.id.tvTaskName);
            tvTaskDetails = itemView.findViewById(R.id.tvTaskDetails);
            tvStatusBadge = itemView.findViewById(R.id.tvStatusBadge);
        }
    }
}
