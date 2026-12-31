package com.tj.spidermandroid;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import java.util.HashMap;
import java.util.Map;

/**
 * Experimental multi-touch virtual XInput pad for Project QUEENS.
 *
 * Integration point: add this view above the SDL surface in GameActivity's
 * mLayout after SDLActivity has created the layout:
 *
 *   touchControls = new TouchControlsView(this);
 *   mLayout.addView(touchControls, new RelativeLayout.LayoutParams(-1, -1));
 *
 * Keep the view above the SDL surface so it receives touch events. This
 * prototype deliberately uses the existing Native.padKey/padAxes JNI bridge.
 */
final class TouchControlsView extends View {
    // xinput.c swaps face-button source pairs (SWAP_FACE_BUTTONS=1).
    // These source codes are intentionally reversed so the drawn labels match XInput A/B/X/Y.
    private static final int KEY_A = 97;
    private static final int KEY_B = 96;
    private static final int KEY_X = 100;
    private static final int KEY_Y = 99;
    private static final int KEY_LB = 102;
    private static final int KEY_RB = 103;
    private static final int KEY_BACK = 109;
    private static final int KEY_START = 108;

    private static final int NONE = -1;
    private static final int LEFT_STICK = 1;
    private static final int RIGHT_STICK = 2;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Map<Integer, Integer> buttonPointers = new HashMap<>();
    private int leftPointer = NONE;
    private int rightPointer = NONE;
    private float leftX, leftY, rightX, rightY;
    private float leftBaseX, leftBaseY, rightBaseX, rightBaseY;
    private float leftRadius, rightRadius, buttonRadius;
    private float width, height;

    TouchControlsView(Context context) {
        super(context);
        setFocusable(false);
        setClickable(true);
        setLayerType(View.LAYER_TYPE_HARDWARE, null);
        setAlpha(0.88f);
    }

    @Override protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        width = w;
        height = h;
        leftBaseX = w * 0.16f;
        leftBaseY = h * 0.73f;
        rightBaseX = w * 0.72f;
        rightBaseY = h * 0.73f;
        leftRadius = Math.min(w, h) * 0.105f;
        rightRadius = leftRadius;
        buttonRadius = Math.min(w, h) * 0.052f;
        leftX = leftY = rightX = rightY = 0f;
    }

    @Override protected void onDraw(Canvas c) {
        super.onDraw(c);
        drawStick(c, leftBaseX, leftBaseY, leftX, leftY, leftRadius);
        drawStick(c, rightBaseX, rightBaseY, rightX, rightY, rightRadius);

        float cx = width * 0.88f, cy = height * 0.70f, step = buttonRadius * 1.9f;
        drawButton(c, cx, cy - step, "Y", KEY_Y);
        drawButton(c, cx - step, cy, "X", KEY_X);
        drawButton(c, cx + step, cy, "B", KEY_B);
        drawButton(c, cx, cy + step, "A", KEY_A);

        drawButton(c, width * 0.34f, height * 0.16f, "LB", KEY_LB);
        drawButton(c, width * 0.66f, height * 0.16f, "RB", KEY_RB);
        drawButton(c, width * 0.44f, height * 0.90f, "BACK", KEY_BACK);
        drawButton(c, width * 0.56f, height * 0.90f, "START", KEY_START);
    }

    private void drawStick(Canvas c, float bx, float by, float ax, float ay, float r) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0x33222222);
        c.drawCircle(bx, by, r, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(2f, r * 0.045f));
        paint.setColor(0x99FFFFFF);
        c.drawCircle(bx, by, r, paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0x88FFFFFF);
        c.drawCircle(bx + ax * r, by + ay * r, r * 0.38f, paint);
    }

    private void drawButton(Canvas c, float x, float y, String label, int key) {
        boolean pressed = buttonPointers.containsValue(key);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(pressed ? 0xCCFFFFFF : 0x66505050);
        c.drawCircle(x, y, buttonRadius, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2f);
        paint.setColor(0xCCFFFFFF);
        c.drawCircle(x, y, buttonRadius, paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(label.length() > 2 ? buttonRadius * 0.43f : buttonRadius * 0.72f);
        paint.setColor(0xFFFFFFFF);
        c.drawText(label, x, y + paint.getTextSize() * 0.34f, paint);
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        int action = e.getActionMasked();
        int index = e.getActionIndex();
        int id = e.getPointerId(index);
        boolean changed = false;

        if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
            float x = e.getX(index), y = e.getY(index);
            if (leftPointer == NONE && distance(x, y, leftBaseX, leftBaseY) <= leftRadius * 1.8f) {
                leftPointer = id;
                updateStick(true, x, y);
                changed = true;
            } else if (rightPointer == NONE && distance(x, y, rightBaseX, rightBaseY) <= rightRadius * 1.8f) {
                rightPointer = id;
                updateStick(false, x, y);
                changed = true;
            } else {
                int key = hitButton(x, y);
                if (key != NONE && !buttonPointers.containsKey(id)) {
                    buttonPointers.put(id, key);
                    Native.padKey(key, true);
                    changed = true;
                }
            }
        } else if (action == MotionEvent.ACTION_MOVE) {
            for (int i = 0; i < e.getPointerCount(); i++) {
                int pointer = e.getPointerId(i);
                if (pointer == leftPointer) { updateStick(true, e.getX(i), e.getY(i)); changed = true; }
                if (pointer == rightPointer) { updateStick(false, e.getX(i), e.getY(i)); changed = true; }
            }
        } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_POINTER_UP
                || action == MotionEvent.ACTION_CANCEL) {
            if (action == MotionEvent.ACTION_CANCEL) {
                releaseControls();
                changed = true;
            } else {
                if (id == leftPointer) { leftPointer = NONE; leftX = leftY = 0f; changed = true; }
                if (id == rightPointer) { rightPointer = NONE; rightX = rightY = 0f; changed = true; }
                Integer key = buttonPointers.remove(id);
                if (key != null) {
                    if (!buttonPointers.containsValue(key)) Native.padKey(key, false);
                    changed = true;
                }
            }
        }

        if (changed) {
            Native.padAxes(leftX, leftY, rightX, rightY, 0f, 0f);
            invalidate();
        }
        return true;
    }

    private void updateStick(boolean left, float x, float y) {
        float bx = left ? leftBaseX : rightBaseX;
        float by = left ? leftBaseY : rightBaseY;
        float r = left ? leftRadius : rightRadius;
        float dx = (x - bx) / r, dy = (y - by) / r;
        float mag = (float)Math.sqrt(dx * dx + dy * dy);
        if (mag > 1f) { dx /= mag; dy /= mag; }
        if (left) { leftX = dx; leftY = dy; }
        else { rightX = dx; rightY = dy; }
    }

    private int hitButton(float x, float y) {
        float cx = width * 0.88f, cy = height * 0.70f, step = buttonRadius * 1.9f;
        if (inside(x, y, cx, cy - step)) return KEY_Y;
        if (inside(x, y, cx - step, cy)) return KEY_X;
        if (inside(x, y, cx + step, cy)) return KEY_B;
        if (inside(x, y, cx, cy + step)) return KEY_A;
        if (inside(x, y, width * 0.34f, height * 0.16f)) return KEY_LB;
        if (inside(x, y, width * 0.66f, height * 0.16f)) return KEY_RB;
        if (inside(x, y, width * 0.44f, height * 0.90f)) return KEY_BACK;
        if (inside(x, y, width * 0.56f, height * 0.90f)) return KEY_START;
        return NONE;
    }

    private boolean inside(float x, float y, float cx, float cy) {
        return distance(x, y, cx, cy) <= buttonRadius * 1.25f;
    }

    private float distance(float x1, float y1, float x2, float y2) {
        float dx = x1 - x2, dy = y1 - y2;
        return (float)Math.sqrt(dx * dx + dy * dy);
    }

    void releaseControls() {
        for (Integer key : buttonPointers.values()) Native.padKey(key, false);
        buttonPointers.clear();
        leftPointer = rightPointer = NONE;
        leftX = leftY = rightX = rightY = 0f;
        Native.padAxes(0f, 0f, 0f, 0f, 0f, 0f);
        invalidate();
    }

    @Override protected void onDetachedFromWindow() {
        releaseControls();
        super.onDetachedFromWindow();
    }
}
