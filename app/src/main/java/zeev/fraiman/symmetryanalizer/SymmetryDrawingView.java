package zeev.fraiman.symmetryanalizer;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.PointF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import androidx.annotation.Nullable;

public class SymmetryDrawingView extends View {

    public enum Mode {
        DRAW,
        LINE
    }

    private Paint figurePaint;
    private Paint linePaint;
    private Paint reflectedPaint;

    private Path figurePath;
    private Path linePath;
    private Path reflectedPath;

    private Mode currentMode = Mode.DRAW;
    private float lineStartX, lineStartY;

    public SymmetryDrawingView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        figurePaint = new Paint();
        figurePaint.setColor(Color.BLACK);
        figurePaint.setStyle(Paint.Style.STROKE);
        figurePaint.setStrokeJoin(Paint.Join.ROUND);
        figurePaint.setStrokeCap(Paint.Cap.ROUND);
        figurePaint.setStrokeWidth(20);
        figurePaint.setAntiAlias(true);

        linePaint = new Paint();
        linePaint.setColor(Color.RED);
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeWidth(7);
        linePaint.setAntiAlias(true);

        reflectedPaint = new Paint(figurePaint);
        reflectedPaint.setColor(Color.GRAY);

        figurePath = new Path();
        linePath = new Path();
        reflectedPath = new Path();
    }

    public void setMode(Mode mode) {
        this.currentMode = mode;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawPath(figurePath, figurePaint);
        canvas.drawPath(linePath, linePaint);
        canvas.drawPath(reflectedPath, reflectedPaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();

        switch (currentMode) {
            case DRAW:
                handleDrawEvent(event, x, y);
                break;
            case LINE:
                handleLineEvent(event, x, y);
                break;
        }
        invalidate();
        return true;
    }

    private void handleDrawEvent(MotionEvent event, float x, float y) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                figurePath.moveTo(x, y);
                break;
            case MotionEvent.ACTION_MOVE:
                figurePath.lineTo(x, y);
                break;
        }
    }

    private void handleLineEvent(MotionEvent event, float x, float y) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                lineStartX = x;
                lineStartY = y;
                linePath.reset();
                reflectedPath.reset(); // Clear previous reflection
                linePath.moveTo(x, y);
                break;
            case MotionEvent.ACTION_MOVE:
                linePath.reset();
                linePath.moveTo(lineStartX, lineStartY);
                linePath.lineTo(x, y);
                break;
            case MotionEvent.ACTION_UP:
                reflectFigure(lineStartX, lineStartY, x, y);
                break;
        }
    }

    public void clearCanvas() {
        figurePath.reset();
        linePath.reset();
        reflectedPath.reset();
        currentMode = Mode.DRAW;
        invalidate();
    }

    private void reflectFigure(float x1, float y1, float x2, float y2) {
        reflectedPath.reset();
        PathMeasure pm = new PathMeasure(figurePath, false);
        float[] pos = new float[2];
        float distance = 0f;
        float length = pm.getLength();

        while (distance < length) {
            pm.getPosTan(distance, pos, null);
            PointF originalPoint = new PointF(pos[0], pos[1]);
            PointF reflectedPoint = getSymmetricPoint(originalPoint, x1, y1, x2, y2);

            if (distance == 0) {
                reflectedPath.moveTo(reflectedPoint.x, reflectedPoint.y);
            } else {
                reflectedPath.lineTo(reflectedPoint.x, reflectedPoint.y);
            }
            distance += 1; // Step length for approximation
        }
    }

    private PointF getSymmetricPoint(PointF p, float x1, float y1, float x2, float y2) {
        float a = y2 - y1;
        float b = x1 - x2;
        float c = -a * x1 - b * y1;

        float denominator = a * a + b * b;
        if (denominator == 0) return p;

        float newX = p.x - 2 * a * (a * p.x + b * p.y + c) / denominator;
        float newY = p.y - 2 * b * (a * p.x + b * p.y + c) / denominator;

        return new PointF(newX, newY);
    }
}