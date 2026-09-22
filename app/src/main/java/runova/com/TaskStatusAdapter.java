package runova.com;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import runova.com.data.database.AppDatabase;
import runova.com.data.model.TaskStatus;
import runova.com.data.util.DateUtils;
import runova.com.util.DailyTaskStateWriter_v1;
import runova.com.util.TaskTimeUtils_v1;

/**
 * V3.1 - Adapter for the daily board status lists and the week preview list.
 *
 * Renders one card per task with a formatted time, the correct type icon, and a
 * live action button: Start Timer for timed tasks, Mark Complete for simple ones.
 * Completed and missed cards carry no action.
 *
 * In week mode the list also carries collapsible day headers; a task is only
 * actionable when it belongs to the current day, other days stay read-only.
 *
 * @version 3.1
 */
public class TaskStatusAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    /** Notified after a task state change so the host screen can reload. */
    public interface OnTaskChangedListener {
        void onTaskChanged();
    }

    /** View types: plain task card or collapsible day header (week list). */
    private static final int TYPE_TASK = 0;
    private static final int TYPE_HEADER = 1;

    /** Items are TaskCardItem_v1 or TaskSection_v1 (day headers, week mode). */
    private final List<Object> items;
    private final Context context;
    private final OnTaskChangedListener listener;
    private boolean weekMode;

    public TaskStatusAdapter(Context context, OnTaskChangedListener listener) {
        this.context = context;
        this.listener = listener;
        this.items = new ArrayList<>();
        this.weekMode = false;
    }

    /** Today mode - flat list of TaskCardItem_v1. */
    public void setTasks(List<TaskCardItem_v1> tasks) {
        this.items.clear();
        if (tasks != null) {
            this.items.addAll(tasks);
        }
        this.weekMode = false;
        notifyDataSetChanged();
    }

    /** Week mode - mixed list of day headers and task cards. */
    public void setWeekItems(List<Object> items) {
        this.items.clear();
        if (items != null) {
            this.items.addAll(items);
        }
        this.weekMode = true;
        notifyDataSetChanged();
    }

    /** V3.1 - Toggle one day section and refresh the flat week list. */
    public void toggleSection(TaskSection_v1 section) {
        if (!weekMode) {
            return;
        }
        section.setExpanded(!section.isExpanded());
        notifyDataSetChanged();
    }

    /** V3.1 - Rebuild the visible week list after a day toggle. */
    public List<Object> buildWeekList(List<TaskSection_v1> sections) {
        List<Object> result = new ArrayList<>();
        for (TaskSection_v1 section : sections) {
            result.add(section);
            if (section.isExpanded()) {
                result.addAll(section.getTasks());
            }
        }
        return result;
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position) instanceof TaskSection_v1 ? TYPE_HEADER : TYPE_TASK;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);
        if (viewType == TYPE_HEADER) {
            return new HeaderHolder(inflater.inflate(
                R.layout.item_section_header_v1, parent, false));
        }
        return new TaskHolder(inflater.inflate(
            R.layout.item_task_status, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Object item = items.get(position);

        if (item instanceof TaskSection_v1) {
            TaskSection_v1 header = (TaskSection_v1) item;
            HeaderHolder h = (HeaderHolder) holder;
            h.tvSectionTitle.setText(header.getTitle());
            h.itemView.setOnClickListener(v -> toggleSection(header));
            return;
        }

        TaskCardItem_v1 task = (TaskCardItem_v1) item;
        TaskHolder h = (TaskHolder) holder;
        boolean actionable = !weekMode || isToday(task);

        h.tvTaskName.setText(task.getTaskName());

        String details = TaskTimeUtils_v1.formatForDisplay(task.getScheduledTime());
        if (task.getDurationMinutes() > 0) {
            details = details + " \u2022 " + task.getDurationMinutes() + " min";
        }
        h.tvTaskDetails.setText(details);

        h.ivTaskIcon.setImageResource(task.getIconResId());

        if (actionable && task.getStatus() == TaskStatus.PENDING) {
            if (task.isRequiresTimer()) {
                h.btnTaskAction.setText("Start Timer");
                h.btnTaskAction.setOnClickListener(v -> startTimer(task));
                h.itemView.setOnClickListener(v -> startTimer(task));
            } else {
                h.btnTaskAction.setText("Mark Complete");
                h.btnTaskAction.setOnClickListener(v -> markComplete(task));
                h.itemView.setOnClickListener(null);
                h.itemView.setClickable(false);
            }
            h.btnTaskAction.setVisibility(View.VISIBLE);
        } else {
            h.btnTaskAction.setVisibility(View.GONE);
            h.itemView.setOnClickListener(null);
            h.itemView.setClickable(false);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    /** True when the card belongs to the current day and may be acted on. */
    private boolean isToday(TaskCardItem_v1 task) {
        return task.getScheduledDateTime() != null
            && DateUtils.isSameDay(task.getScheduledDateTime(), DateUtils.getToday());
    }

    private void startTimer(TaskCardItem_v1 task) {
        Intent intent = new Intent(context, ActivityTimerActivity_v1.class);
        intent.putExtra("TASK_ID", task.getTaskId());
        intent.putExtra("TASK_NAME", task.getTaskName());
        intent.putExtra("DURATION_MINUTES", task.getDurationMinutes());
        context.startActivity(intent);
    }

    private void markComplete(TaskCardItem_v1 task) {
        AppDatabase db = AppDatabase.getInstance(context);
        AppDatabase.getDatabaseExecutor().execute(() -> {
            DailyTaskStateWriter_v1.markFinished(
                db, task.getTaskId(), DateUtils.getToday(), "Marked complete");

            if (context instanceof Activity) {
                ((Activity) context).runOnUiThread(() -> {
                    Toast.makeText(context, task.getTaskName() + " completed!",
                        Toast.LENGTH_SHORT).show();
                    if (listener != null) {
                        listener.onTaskChanged();
                    }
                });
            }
        });
    }

    /** Task card holder. */
    static class TaskHolder extends RecyclerView.ViewHolder {
        final ImageView ivTaskIcon;
        final TextView tvTaskName;
        final TextView tvTaskDetails;
        final Button btnTaskAction;

        TaskHolder(@NonNull View itemView) {
            super(itemView);
            ivTaskIcon = itemView.findViewById(R.id.ivTaskIcon);
            tvTaskName = itemView.findViewById(R.id.tvTaskName);
            tvTaskDetails = itemView.findViewById(R.id.tvTaskDetails);
            btnTaskAction = itemView.findViewById(R.id.btnTaskAction);
        }
    }

    /** Day header holder for the week list. */
    static class HeaderHolder extends RecyclerView.ViewHolder {
        final TextView tvSectionTitle;

        HeaderHolder(@NonNull View itemView) {
            super(itemView);
            tvSectionTitle = itemView.findViewById(R.id.tv_section_title);
        }
    }
}
