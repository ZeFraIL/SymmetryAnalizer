package zeev.fraiman.symmetryanalizer;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomsheet.BottomSheetBehavior;

public class SymmetryDrawingActivity extends AppCompatActivity {

    private SymmetryDrawingView symmetryDrawingView;
    private Button drawLineButton;
    private Button clearButton;
    private Button helpButton;
    private BottomSheetBehavior<FrameLayout> bottomSheetBehavior;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_symmetry_drawing);

        symmetryDrawingView = findViewById(R.id.symmetry_drawing_view);
        drawLineButton = findViewById(R.id.draw_line_button);
        clearButton = findViewById(R.id.clear_button);
        helpButton = findViewById(R.id.help_button);

        FrameLayout bottomSheet = findViewById(R.id.bottom_sheet);
        bottomSheetBehavior = BottomSheetBehavior.from(bottomSheet);
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_HIDDEN);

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

        drawLineButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                symmetryDrawingView.setMode(SymmetryDrawingView.Mode.LINE);
            }
        });

        clearButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                symmetryDrawingView.clearCanvas();
            }
        });
    }
}