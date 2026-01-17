package zeev.fraiman.symmetryanalizer;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Point;
import android.graphics.PointF;
import android.os.AsyncTask;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

public class DrawingView extends View {

    public enum Mode {
        DRAW,
        LINE
    }

    public interface OnSymmetryAnalysisCompleteListener {
        void onAnalysisStart();
        void onManualAnalysisComplete(boolean isSymmetric);
        void onAutoAnalysisComplete(List<Line> symmetryAxes);
    }

    private Paint figurePaint;
    private Paint linePaint;
    private Paint axisPaint;
    private Path figurePath;
    private Path linePath;
    private List<Line> symmetryAxes = new ArrayList<>();

    private Mode currentMode = Mode.DRAW;
    private float lineStartX, lineStartY;

    private OnSymmetryAnalysisCompleteListener analysisListener;

    public DrawingView(Context context, @Nullable AttributeSet attrs) {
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

        axisPaint = new Paint();
        axisPaint.setColor(Color.BLUE);
        axisPaint.setStyle(Paint.Style.STROKE);
        axisPaint.setStrokeWidth(5);
        axisPaint.setAntiAlias(true);

        figurePath = new Path();
        linePath = new Path();
    }

    public void setMode(Mode mode) {
        currentMode = mode;
        linePath.reset();
        symmetryAxes.clear();
        invalidate();
    }

    public void setOnSymmetryAnalysisCompleteListener(OnSymmetryAnalysisCompleteListener listener) {
        this.analysisListener = listener;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawPath(figurePath, figurePaint);
        canvas.drawPath(linePath, linePaint);
        for (Line axis : symmetryAxes) {
            canvas.drawLine(axis.startX, axis.startY, axis.endX, axis.endY, axisPaint);
        }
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
                linePath.moveTo(x, y);
                break;
            case MotionEvent.ACTION_MOVE:
                linePath.reset();
                linePath.moveTo(lineStartX, lineStartY);
                linePath.lineTo(x, y);
                break;
            case MotionEvent.ACTION_UP:
                if (analysisListener != null) {
                    analysisListener.onAnalysisStart();
                }
                analyzeSymmetry(x, y);
                break;
        }
    }

    public void clearCanvas() {
        figurePath.reset();
        linePath.reset();
        symmetryAxes.clear();
        invalidate();
    }

    private void analyzeSymmetry(float lineEndX, float lineEndY) {
        Bitmap bitmap = Bitmap.createBitmap(getWidth(), getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        draw(canvas);

        new ManualSymmetryTask(bitmap, lineStartX, lineStartY, lineEndX, lineEndY, analysisListener).execute();
    }

    public void autoAnalyzeSymmetry() {
        if (analysisListener != null) {
            analysisListener.onAnalysisStart();
        }
        Bitmap bitmap = Bitmap.createBitmap(getWidth(), getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        draw(canvas);

        new AutoSymmetryTask(bitmap, getWidth(), getHeight(), analysisListener).execute();
    }

    public void setSymmetryAxes(List<Line> axes) {
        this.symmetryAxes = axes;
        invalidate();
    }

    public static class Line {
        public float startX, startY, endX, endY;

        public Line(float startX, float startY, float endX, float endY) {
            this.startX = startX;
            this.startY = startY;
            this.endX = endX;
            this.endY = endY;
        }
    }

    private static class ManualSymmetryTask extends AsyncTask<Void, Void, Boolean> {

        private Bitmap bitmap;
        private float lineStartX, lineStartY, lineEndX, lineEndY;
        private OnSymmetryAnalysisCompleteListener listener;

        ManualSymmetryTask(Bitmap bitmap, float lineStartX, float lineStartY, float lineEndX, float lineEndY, OnSymmetryAnalysisCompleteListener listener) {
            this.bitmap = bitmap;
            this.lineStartX = lineStartX;
            this.lineStartY = lineStartY;
            this.lineEndX = lineEndX;
            this.lineEndY = lineEndY;
            this.listener = listener;
        }

        @Override
        protected Boolean doInBackground(Void... voids) {
            List<Point> figurePoints = getFigurePoints(bitmap);

            for (Point p : figurePoints) {
                Point symmetricPoint = getSymmetricPoint(p, lineStartX, lineStartY, lineEndX, lineEndY);

                if (!isPointInFigure(symmetricPoint, bitmap)) {
                    return false;
                }
            }
            return true;
        }

        @Override
        protected void onPostExecute(Boolean isSymmetric) {
            if (listener != null) {
                listener.onManualAnalysisComplete(isSymmetric);
            }
        }

        private List<Point> getFigurePoints(Bitmap bitmap) {
            List<Point> points = new ArrayList<>();
            for (int x = 0; x < bitmap.getWidth(); x++) {
                for (int y = 0; y < bitmap.getHeight(); y++) {
                    if (bitmap.getPixel(x, y) == Color.BLACK) {
                        points.add(new Point(x, y));
                    }
                }
            }
            return points;
        }

        private Point getSymmetricPoint(Point p, float x1, float y1, float x2, float y2) {
            float a = y2 - y1;
            float b = x1 - x2;
            float c = -a * x1 - b * y1;

            float denominator = a * a + b * b;
            if (denominator == 0) return p;

            float x = p.x - 2 * a * (a * p.x + b * p.y + c) / denominator;
            float y = p.y - 2 * b * (a * p.x + b * p.y + c) / denominator;

            return new Point(Math.round(x), Math.round(y));
        }

        private boolean isPointInFigure(Point p, Bitmap bitmap) {
            if (p.x < 0 || p.x >= bitmap.getWidth() || p.y < 0 || p.y >= bitmap.getHeight()) {
                return false;
            }

            for (int i = -5; i <= 5; i++) {
                for (int j = -5; j <= 5; j++) {
                    int checkX = p.x + i;
                    int checkY = p.y + j;
                    if (checkX >= 0 && checkX < bitmap.getWidth() && checkY >= 0 && checkY < bitmap.getHeight()) {
                        if (bitmap.getPixel(checkX, checkY) == Color.BLACK) {
                            return true;
                        }
                    }
                }
            }
            return false;
        }
    }

    private static class AutoSymmetryTask extends AsyncTask<Void, Void, List<Line>> {

        private Bitmap bitmap;
        private int width, height;
        private OnSymmetryAnalysisCompleteListener listener;

        AutoSymmetryTask(Bitmap bitmap, int width, int height, OnSymmetryAnalysisCompleteListener listener) {
            this.bitmap = bitmap;
            this.width = width;
            this.height = height;
            this.listener = listener;
        }

        @Override
        protected List<Line> doInBackground(Void... voids) {
            List<Point> figurePoints = getFigurePoints(bitmap);
            if (figurePoints.isEmpty()) {
                return new ArrayList<>();
            }

            PointF centroid = getCentroid(figurePoints);
            List<Line> symmetryAxes = new ArrayList<>();

            for (int angle = 0; angle < 180; angle++) {
                double rad = Math.toRadians(angle);
                float endX = (float) (centroid.x + Math.cos(rad) * width);
                float endY = (float) (centroid.y + Math.sin(rad) * height);

                if (isSymmetric(figurePoints, centroid.x, centroid.y, endX, endY)) {
                    symmetryAxes.add(new Line(centroid.x, centroid.y, endX, endY));
                }
            }

            return symmetryAxes;
        }

        @Override
        protected void onPostExecute(List<Line> lines) {
            if (listener != null) {
                listener.onAutoAnalysisComplete(lines);
            }
        }

        private boolean isSymmetric(List<Point> points, float x1, float y1, float x2, float y2) {
            for (Point p : points) {
                Point symmetricPoint = getSymmetricPoint(p, x1, y1, x2, y2);
                if (!isPointInFigure(symmetricPoint, bitmap)) {
                    return false;
                }
            }
            return true;
        }

        private PointF getCentroid(List<Point> points) {
            float sumX = 0;
            float sumY = 0;
            for (Point p : points) {
                sumX += p.x;
                sumY += p.y;
            }
            return new PointF(sumX / points.size(), sumY / points.size());
        }

        private List<Point> getFigurePoints(Bitmap bitmap) {
            List<Point> points = new ArrayList<>();
            for (int x = 0; x < bitmap.getWidth(); x++) {
                for (int y = 0; y < bitmap.getHeight(); y++) {
                    if (bitmap.getPixel(x, y) == Color.BLACK) {
                        points.add(new Point(x, y));
                    }
                }
            }
            return points;
        }

        private Point getSymmetricPoint(Point p, float x1, float y1, float x2, float y2) {
            float a = y2 - y1;
            float b = x1 - x2;
            float c = -a * x1 - b * y1;

            float denominator = a * a + b * b;
            if (denominator == 0) return p;

            float x = p.x - 2 * a * (a * p.x + b * p.y + c) / denominator;
            float y = p.y - 2 * b * (a * p.x + b * p.y + c) / denominator;

            return new Point(Math.round(x), Math.round(y));
        }

        private boolean isPointInFigure(Point p, Bitmap bitmap) {
            if (p.x < 0 || p.x >= bitmap.getWidth() || p.y < 0 || p.y >= bitmap.getHeight()) {
                return false;
            }

            for (int i = -5; i <= 5; i++) {
                for (int j = -5; j <= 5; j++) {
                    int checkX = p.x + i;
                    int checkY = p.y + j;
                    if (checkX >= 0 && checkX < bitmap.getWidth() && checkY >= 0 && checkY < bitmap.getHeight()) {
                        if (bitmap.getPixel(checkX, checkY) == Color.BLACK) {
                            return true;
                        }
                    }
                }
            }
            return false;
        }
    }
}
