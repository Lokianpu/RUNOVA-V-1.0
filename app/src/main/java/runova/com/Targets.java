package runova.com;

import android.animation.ObjectAnimator;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import runova.com.data.database.AppDatabase;
import runova.com.data.model.TaskStatus;
import runova.com.util.TodayBoardResolver_v1;

/**
 * V3 - Today's board. The primary daily routine screen.
 *
 * Renders today's resolved board as three expandable status sections, with live
 * START and Mark Complete actions. The first non-empty section opens by default,
 * so an all-missed day still shows content instead of empty headers.
 *
 * Accessible from the navigation bar "Targets" destination.
 *
 * @version 3.0
 */
public class Targets extends AppCompatActivity {

    private AppDatabase db;

    private TextView tvLevelChip;
    private TextView tvSummary;

    private Section pendingSection;
    private Section completedSection;
    private Section missedSection;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_targets);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main3), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = AppDatabase.getInstance(this);

        setupViews();
        setupSections();
        loadBoard();

        NavigationBar.setup(this);
    }

    /** V3 - Bind the level chip and the progress summary */
    private void setupViews() {
        tvLevelChip = findViewById(R.id.tvLevelChip);
        tvSummary = findViewById(R.id.tvTargetsSummary);
    }

    /** V3 - Build the three expandable status sections */
    private void setupSections() {
        pendingSection = new Section(R.id.headerPending, R.id.cardPending,
            R.id.rvPendingTasks, R.id.tvPendingEmpty, R.id.badgePendingCount,
            R.id.arrowPending, true);
        completedSection = new Section(R.id.headerCompleted, R.id.cardCompleted,
            R.id.rvCompletedTasks, R.id.tvCompletedEmpty, R.id.badgeCompletedCount,
            R.id.arrowCompleted, false);
        missedSection = new Section(R.id.headerMissed, R.id.cardMissed,
            R.id.rvMissedTasks, R.id.tvMissedEmpty, R.id.badgeMissedCount,
            R.id.arrowMissed, false);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBoard();
    }

    /**
     * V3 - One collapsible status section: header, card, list, badge and arrow.
     */
    private class Section {
        final View header;
        final View card;
        final RecyclerView list;
        final TextView empty;
        final TextView badge;
        final ImageView arrow;
        final TaskStatusAdapter adapter;
        boolean expanded;

        Section(int headerId, int cardId, int listId, int emptyId,
                int badgeId, int arrowId, boolean expanded) {
            this.header = findViewById(headerId);
            this.card = findViewById(cardId);
            this.list = findViewById(listId);
            this.empty = findViewById(emptyId);
            this.badge = findViewById(badgeId);
            this.arrow = findViewById(arrowId);
            this.expanded = expanded;

            this.adapter = new TaskStatusAdapter(Targets.this, () -> loadBoard());
            this.list.setLayoutManager(new LinearLayoutManager(Targets.this));
            this.list.setAdapter(this.adapter);

            View.OnClickListener toggle = v -> toggle();
            this.header.setOnClickListener(toggle);
            if (this.card != null) {
                this.card.setOnClickListener(toggle);
            }
        }

        void bind(List<TaskCardItem_v1> tasks) {
            adapter.setTasks(tasks);
            badge.setText(String.valueOf(tasks.size()));
            updateVisibility(!tasks.isEmpty());
        }

        void toggle() {
            expanded = !expanded;
            updateVisibility(adapter.getItemCount() > 0);
        }

        void updateVisibility(boolean hasItems) {
            boolean showList = expanded && hasItems;
            boolean showEmpty = expanded && !hasItems;
            list.setVisibility(showList ? View.VISIBLE : View.GONE);
            empty.setVisibility(showEmpty ? View.VISIBLE : View.GONE);
            animateArrow(arrow, expanded ? 0 : 180);
        }
    }

    private void animateArrow(ImageView arrow, float targetRotation) {
        ObjectAnimator.ofFloat(arrow, "rotation", targetRotation)
            .setDuration(200)
            .start();
    }

    /** V3 - Load today's board from the resolver */
    private void loadBoard() {
        AppDatabase.getDatabaseExecutor().execute(() -> {
            try {
                TodayBoard_v1 board = TodayBoardResolver_v1.resolveToday(db, new Date());

                if (board == null) {
                    runOnUiThread(() -> {
                        tvLevelChip.setText("Not set");
                        tvSummary.setText("Complete the questionnaire to get your routine.");
                        pendingSection.bind(new ArrayList<TaskCardItem_v1>());
                        completedSection.bind(new ArrayList<TaskCardItem_v1>());
                        missedSection.bind(new ArrayList<TaskCardItem_v1>());
                    });
                    return;
                }

                List<TaskCardItem_v1> pending = collect(board, TaskStatus.PENDING);
                List<TaskCardItem_v1> completed = collect(board, TaskStatus.FINISHED);
                List<TaskCardItem_v1> missed = collect(board, TaskStatus.MISSED);

                runOnUiThread(() -> {
                    tvLevelChip.setText(board.getLevelLabel());
                    tvSummary.setText(board.getSummaryLine());

                    // Open the first non-empty section so the board is never blank
                    completedSection.expanded = false;
                    missedSection.expanded = false;
                    pendingSection.expanded = !pending.isEmpty();
                    if (pending.isEmpty() && !completed.isEmpty()) {
                        completedSection.expanded = true;
                    } else if (pending.isEmpty() && completed.isEmpty() && !missed.isEmpty()) {
                        missedSection.expanded = true;
                    }

                    pendingSection.bind(pending);
                    completedSection.bind(completed);
                    missedSection.bind(missed);
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Error loading tasks: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
                    tvSummary.setText("Could not load today's tasks.");
                });
            }
        });
    }

    /** V3 - Collect cards of one status from the resolved board */
    private List<TaskCardItem_v1> collect(TodayBoard_v1 board, TaskStatus status) {
        List<TaskCardItem_v1> result = new ArrayList<>();
        for (TaskSection_v1 section : board.getSections()) {
            for (TaskCardItem_v1 card : section.getTasks()) {
                if (card.getStatus() == status) {
                    result.add(card);
                }
            }
        }
        return result;
    }
}