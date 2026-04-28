package com.example.colortiles;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.AsyncTask;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Toast;

import java.util.Random;

public class TileGameView extends View {
    private final int gridSize = 4;
    private final boolean[][] tiles = new boolean[gridSize][gridSize];

    private Paint paintCyan, paintPink, paintBackground;

    private float animProgress = 1.0f;
    private int animX = -1, animY = -1;
    private boolean isAnimating = false;

    public TileGameView(Context context) {
        super(context);
        init();
    }

    public TileGameView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {

        setLayerType(LAYER_TYPE_SOFTWARE, null);

        paintCyan = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintCyan.setColor(Color.parseColor("#00FFFF"));
        paintCyan.setShadowLayer(25, 0, 0, Color.parseColor("#00FFFF"));

        paintPink = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintPink.setColor(Color.parseColor("#FF007F"));
        paintPink.setShadowLayer(25, 0, 0, Color.parseColor("#FF007F"));

        paintBackground = new Paint();
        paintBackground.setColor(Color.parseColor("#121212"));

        Random r = new Random();
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                tiles[i][j] = r.nextBoolean();
            }
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        canvas.drawRect(0, 0, getWidth(), getHeight(), paintBackground);

        float width = getWidth();
        float tileSize = width / gridSize;
        float padding = tileSize * 0.15f;
        float topOffset = (getHeight() - width) / 2;

        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                float left = j * tileSize + padding;
                float top = i * tileSize + topOffset + padding;
                float right = left + tileSize - 2 * padding;
                float bottom = top + tileSize - 2 * padding;

                float scale = 1.0f;
                boolean isFlippingTile = (i == animX || j == animY);

                if (isAnimating && isFlippingTile) {
                    scale = (float) Math.abs(Math.cos(animProgress * Math.PI));
                }

                float cx = (left + right) / 2;
                float cy = (top + bottom) / 2;
                float w = ((right - left) / 2) * scale;
                float h = ((bottom - top) / 2) * scale;

                RectF rect = new RectF(cx - w, cy - h, cx + w, cy + h);

                boolean isCyan = tiles[i][j];
                if (isAnimating && isFlippingTile && animProgress >= 0.5f) {
                    isCyan = !isCyan;
                }

                canvas.drawRoundRect(rect, 30, 30, isCyan ? paintCyan : paintPink);
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            if (isAnimating) return true;

            float width = getWidth();
            float tileSize = width / gridSize;
            float topOffset = (getHeight() - width) / 2;

            int j = (int) (event.getX() / tileSize);
            int i = (int) ((event.getY() - topOffset) / tileSize);

            if (i >= 0 && i < gridSize && j >= 0 && j < gridSize) {
                animX = i;
                animY = j;
                new FlipAnimationTask().execute();
            }
            return true;
        }
        return super.onTouchEvent(event);
    }

    public void reset() {
        init();
        invalidate();
    }

    private void checkWin() {
        boolean allRed = true;
        boolean allBlue = true;

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                if (tiles[i][j]) {
                    allRed = false;
                } else {
                    allBlue = false;
                }
            }
        }

        if (allRed) {
            Toast.makeText(this.getContext(), "Все плитки красные! Вы выиграли!🏆", Toast.LENGTH_LONG).show();
        } else if (allBlue) {
            Toast.makeText(this.getContext(), "Все плитки голубые! Вы выиграли!🏆", Toast.LENGTH_LONG).show();
        }
    }


    private class FlipAnimationTask extends AsyncTask<Void, Float, Void> {
        @Override
        protected void onPreExecute() {
            isAnimating = true;
            animProgress = 0.0f;
        }

        @Override
        protected Void doInBackground(Void... voids) {
            long durationMs = 350;
            long startTime = System.currentTimeMillis();

            while (true) {
                long elapsed = System.currentTimeMillis() - startTime;

                if (elapsed >= durationMs) {
                    publishProgress(1.0f);
                    break;
                }

                float progress = (float) elapsed / durationMs;
                publishProgress(progress);

                try {
                    Thread.sleep(16);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            return null;
        }

        @Override
        protected void onProgressUpdate(Float... values) {
            animProgress = values[0];
            invalidate();
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            animProgress = 1.0f;
            isAnimating = false;

            for (int k = 0; k < gridSize; k++) {
                tiles[animX][k] = !tiles[animX][k];
                tiles[k][animY] = !tiles[k][animY];
            }
            tiles[animX][animY] = !tiles[animX][animY];

            invalidate();
            checkWin();
        }
    }
}