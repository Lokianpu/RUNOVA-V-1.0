package runova.com;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * V1 - RecyclerView adapter with multiple view types for task sections
 * Supports PENDING (timed/simple), COMPLETED, MISSED sections with expand/collapse
 * 
 * Expandable: Add swipe actions, animations, custom item decorations in V2
 * @version 1.0
 */
public class TaskCardAdapter_v1 extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    
    // View type constants
    private static final int TYPE_SECTION_HEADER = 0;
    private static final int TYPE_PENDING_TIMED = 1;
    private static final int TYPE_PENDING_SIMPLE = 2;
    private static final int TYPE_COMPLETED = 3;
    private static final int TYPE_MISSED = 4;
    
    private List<Object> items; // Mixed: TaskSection_v1 + TaskCardItem_v1
    private OnTaskActionListener listener;
    
    // V1 - Constructor
    public TaskCardAdapter_v1(OnTaskActionListener listener) {
        this.items = new ArrayList<>();
        this.listener = listener;
    }
    
    /**
     * V1 - Update adapter with flattened section + task list
     */
    public void updateItems(List<Object> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }
    
    /**
     * V1 - Get current items list (for section toggle)
     */
    public List<Object> getItems() {
        return items;
    }
    
    @Override
    public int getItemViewType(int position) {
        Object item = items.get(position);
        
        if (item instanceof TaskSection_v1) {
            return TYPE_SECTION_HEADER;
        }
        
        TaskCardItem_v1 task = (TaskCardItem_v1) item;
        
        switch (task.getStatus()) {
            case FINISHED:
                return TYPE_COMPLETED;
            case MISSED:
                return TYPE_MISSED;
            case PENDING:
            default:
                return task.isRequiresTimer() ? TYPE_PENDING_TIMED : TYPE_PENDING_SIMPLE;
        }
    }
    
    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        
        switch (viewType) {
            case TYPE_SECTION_HEADER:
                View headerView = inflater.inflate(R.layout.item_section_header_v1, parent, false);
                return new SectionHeaderViewHolder(headerView);
                
            case TYPE_PENDING_TIMED:
                View timedView = inflater.inflate(R.layout.item_task_card_pending_timed_v1, parent, false);
                return new PendingTimedViewHolder(timedView);
                
            case TYPE_PENDING_SIMPLE:
                View simpleView = inflater.inflate(R.layout.item_task_card_pending_simple_v1, parent, false);
                return new PendingSimpleViewHolder(simpleView);
                
            case TYPE_COMPLETED:
                View completedView = inflater.inflate(R.layout.item_task_card_completed_v1, parent, false);
                return new CompletedViewHolder(completedView);
                
            case TYPE_MISSED:
                View missedView = inflater.inflate(R.layout.item_task_card_missed_v1, parent, false);
                return new MissedViewHolder(missedView);
                
            default:
                View defaultView = inflater.inflate(R.layout.item_task_card_pending_simple_v1, parent, false);
                return new PendingSimpleViewHolder(defaultView);
        }
    }
    
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Object item = items.get(position);
        
        if (holder instanceof SectionHeaderViewHolder) {
            ((SectionHeaderViewHolder) holder).bind((TaskSection_v1) item);
        } else if (holder instanceof PendingTimedViewHolder) {
            ((PendingTimedViewHolder) holder).bind((TaskCardItem_v1) item);
        } else if (holder instanceof PendingSimpleViewHolder) {
            ((PendingSimpleViewHolder) holder).bind((TaskCardItem_v1) item);
        } else if (holder instanceof CompletedViewHolder) {
            ((CompletedViewHolder) holder).bind((TaskCardItem_v1) item);
        } else if (holder instanceof MissedViewHolder) {
            ((MissedViewHolder) holder).bind((TaskCardItem_v1) item);
        }
    }
    
    @Override
    public int getItemCount() {
        return items.size();
    }
    
    // ========== ViewHolder Classes ==========
    
    /**
     * V1 - Section header ViewHolder (expandable/collapsible)
     */
    class SectionHeaderViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle;
        ImageView ivArrow;
        TaskSection_v1 section;
        
        SectionHeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_section_title);
            ivArrow = itemView.findViewById(R.id.iv_expand_arrow);
            
            itemView.setOnClickListener(v -> {
                if (listener != null && section != null) {
                    listener.onSectionToggle(section, getAdapterPosition());
                }
            });
        }
        
        void bind(TaskSection_v1 section) {
            this.section = section;
            tvTitle.setText(section.getTitle());
            
            // Rotate arrow based on expansion state
            if (section.isExpanded()) {
                ivArrow.setRotation(180); // Down arrow
            } else {
                ivArrow.setRotation(0); // Right arrow
            }
        }
    }
    
    /**
     * V1 - Pending timed activity ViewHolder (START button)
     */
    class PendingTimedViewHolder extends RecyclerView.ViewHolder {
        ImageView ivIcon;
        TextView tvTaskName;
        TextView tvDuration;
        TextView tvScheduledTime;
        Button btnStart;
        
        PendingTimedViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.iv_task_icon);
            tvTaskName = itemView.findViewById(R.id.tv_task_name);
            tvDuration = itemView.findViewById(R.id.tv_duration);
            tvScheduledTime = itemView.findViewById(R.id.tv_scheduled_time);
            btnStart = itemView.findViewById(R.id.btn_start);
        }
        
        void bind(TaskCardItem_v1 task) {
            ivIcon.setImageResource(task.getIconResId());
            tvTaskName.setText(task.getTaskName());
            tvDuration.setText(task.getDurationMinutes() + " minutes");
            tvScheduledTime.setText(task.getScheduledTime());
            
            btnStart.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onStartActivity(task);
                }
            });
        }
    }
    
    /**
     * V1 - Pending simple task ViewHolder (DONE button)
     */
    class PendingSimpleViewHolder extends RecyclerView.ViewHolder {
        ImageView ivIcon;
        TextView tvTaskName;
        TextView tvScheduledTime;
        Button btnDone;
        
        PendingSimpleViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.iv_task_icon);
            tvTaskName = itemView.findViewById(R.id.tv_task_name);
            tvScheduledTime = itemView.findViewById(R.id.tv_scheduled_time);
            btnDone = itemView.findViewById(R.id.btn_done);
        }
        
        void bind(TaskCardItem_v1 task) {
            ivIcon.setImageResource(task.getIconResId());
            tvTaskName.setText(task.getTaskName());
            tvScheduledTime.setText(task.getScheduledTime());
            
            btnDone.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onMarkDone(task);
                }
            });
        }
    }
    
    /**
     * V1 - Completed task ViewHolder (checkmark icon, no buttons)
     */
    class CompletedViewHolder extends RecyclerView.ViewHolder {
        TextView tvTaskName;
        TextView tvCompletedTime;
        
        CompletedViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTaskName = itemView.findViewById(R.id.tv_task_name);
            tvCompletedTime = itemView.findViewById(R.id.tv_completed_time);
        }
        
        void bind(TaskCardItem_v1 task) {
            tvTaskName.setText(task.getTaskName());
            tvCompletedTime.setText(task.getCompletedTimeText());
        }
    }
    
    /**
     * V1 - Missed task ViewHolder (X icon, no buttons)
     */
    class MissedViewHolder extends RecyclerView.ViewHolder {
        TextView tvTaskName;
        TextView tvMissedTime;
        
        MissedViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTaskName = itemView.findViewById(R.id.tv_task_name);
            tvMissedTime = itemView.findViewById(R.id.tv_missed_time);
        }
        
        void bind(TaskCardItem_v1 task) {
            tvTaskName.setText(task.getTaskName());
            tvMissedTime.setText("Missed at " + task.getScheduledTime());
        }
    }
    
    // ========== Callback Interface ==========
    
    /**
     * V1 - Interface for task action callbacks
     */
    public interface OnTaskActionListener {
        void onStartActivity(TaskCardItem_v1 task);
        void onMarkDone(TaskCardItem_v1 task);
        void onSectionToggle(TaskSection_v1 section, int position);
    }
}
