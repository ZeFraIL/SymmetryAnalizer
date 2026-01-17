package zeev.fraiman.symmetryanalizer;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomsheet.BottomSheetBehavior;

import java.util.List;

public class DrawingActivity extends AppCompatActivity implements DrawingView.OnSymmetryAnalysisCompleteListener {

    private DrawingView drawingView;
    private Button autoAnalyzeButton;
    private Button manualAnalyzeButton;
    private Button clearButton;
    private Button helpButton;
    private ProgressDialog progressDialog;
    private BottomSheetBehavior<FrameLayout> bottomSheetBehavior;

    private enum Mode {
        DRAW,
        MANUAL_ANALYZE
    }

    private Mode currentMode = Mode.DRAW;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_drawing);

        drawingView = findViewById(R.id.drawing_view);
        autoAnalyzeButton = findViewById(R.id.auto_analyze_button);
        manualAnalyzeButton = findViewById(R.id.manual_analyze_button);
        clearButton = findViewById(R.id.clear_button);
        helpButton = findViewById(R.id.help_button);

        FrameLayout bottomSheet = findViewById(R.id.bottom_sheet);
        bottomSheetBehavior = BottomSheetBehavior.from(bottomSheet);
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_HIDDEN);

        drawingView.setOnSymmetryAnalysisCompleteListener(this);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Analyzing...");
        progressDialog.setCancelable(false);

        helpButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (bottomSheetBehavior.getState() != BottomSheetBehavior.STATE_EXPANDED) {
                    bottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
                } else {
                    bottomSheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
                }
            }
        });

        autoAnalyzeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                drawingView.autoAnalyzeSymmetry();
            }
        });

        manualAnalyzeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                currentMode = Mode.MANUAL_ANALYZE;
                drawingView.setMode(DrawingView.Mode.LINE);
            }
        });

        clearButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                drawingView.clearCanvas();
                currentMode = Mode.DRAW;
                drawingView.setMode(DrawingView.Mode.DRAW);
            }
        });
    }

    @Override
    public void onAnalysisStart() {
        progressDialog.show();
    }

    @Override
    public void onManualAnalysisComplete(boolean isSymmetric) {
        progressDialog.dismiss();
        String message = isSymmetric ? "The figure is symmetric" : "The figure is not symmetric";
        showResultDialog(message);
        currentMode = Mode.DRAW;
        drawingView.setMode(DrawingView.Mode.DRAW);
    }

    @Override
    public void onAutoAnalysisComplete(List<DrawingView.Line> symmetryAxes) {
        progressDialog.dismiss();
        drawingView.setSymmetryAxes(symmetryAxes);
        String message = "Found " + symmetryAxes.size() + " symmetry axes";
        showResultDialog(message);
    }

    private void showResultDialog(String message) {
        new AlertDialog.Builder(this)
                .setTitle("Analysis Result")
                .setMessage(message)
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                })
                .show();
    }
}