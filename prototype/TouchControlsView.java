package com.tj.spidermandroid;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import java.util.HashMap;
import java.util.Map;

/**
 * Project QUEENS touch HUD.
 *
 * Visual direction: dark forged-metal plates, muted ivory glyphs and restrained
 * amber/gold edge lighting. Input is routed through the existing XInput JNI bridge.
 */
final class TouchControlsView extends View {
    // Source codes compensate for SWAP_FACE_BUTTONS=1 in the native XInput bridge.
    private static final int KEY_A = 97, KEY_B = 96, KEY_X = 100, KEY_Y = 99;
    private static final int KEY_LB = 102, KEY_RB = 103, KEY_BACK = 109, KEY_START = 108;
    private static final int TRIGGER_LT = -2, TRIGGER_RT = -3;
    private static final int NONE = -1;
    private static final int LEFT_STICK = 1, RIGHT_STICK = 2;

    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Map<Integer, Integer> heldPointers = new HashMap<>();
    private int leftPointer = NONE, rightPointer = NONE;
    private float lx, ly, rx, ry, lt, rt;
    private float w, h, unit, stickR, buttonR;
    private float leftBaseX, leftBaseY, rightBaseX, rightBaseY;
    private float aX, aY, bX, bY, xX, xY, yX, yY;
    private float lbX, lbY, rbX, rbY, ltX, ltY, rtX, rtY;
    private float backX, backY, startX, startY;

    TouchControlsView(Context context) {
        super(context);
        setFocusable(false);
        setClickable(true);
        setLayerType(View.LAYER_TYPE_HARDWARE, null);
        setAlpha(0.96f);
    }

    @Override protected void onSizeChanged(int width, int height, int oldw, int oldh) {
        w = width; h = height;
        unit = Math.min(w, h);
        stickR = unit * 0.105f;
        buttonR = unit * 0.050f;

        leftBaseX = w * 0.145f; leftBaseY = h * 0.735f;
        rightBaseX = w * 0.735f; rightBaseY = h * 0.735f;

        float cx = w * 0.875f, cy = h * 0.685f, step = buttonR * 1.92f;
        yX = cx; yY = cy - step;
        xX = cx - step; xY = cy;
        bX = cx + step; bY = cy;
        aX = cx; aY = cy + step;

        ltX = w * 0.115f; ltY = h * 0.105f;
        lbX = w * 0.285f; lbY = h * 0.105f;
        rbX = w * 0.715f; rbY = h * 0.105f;
        rtX = w * 0.885f; rtY = h * 0.105f;
        backX = w * 0.465f; backY = h * 0.925f;
        startX = w * 0.535f; startY = h * 0.925f;
    }

    @Override protected void onDraw(Canvas c) {
        super.onDraw(c);
        drawStick(c, leftBaseX, leftBaseY, lx, ly, "MOVE");
        drawStick(c, rightBaseX, rightBaseY, rx, ry, "CAM");

        drawTrigger(c, ltX, ltY, "LT", TRIGGER_LT);
        drawButton(c, lbX, lbY, "L1", KEY_LB, "shield");
        drawButton(c, rbX, rbY, "R1", KEY_RB, "web");
        drawTrigger(c, rtX, rtY, "RT", TRIGGER_RT);

        drawButton(c, yX, yY, "Y", KEY_Y, "interact");
        drawButton(c, xX, xY, "X", KEY_X, "strike");
        drawButton(c, bX, bY, "B", KEY_B, "dodge");
        drawButton(c, aX, aY, "A", KEY_A, "jump");
        drawUtility(c, backX, backY, "VIEW", KEY_BACK);
        drawUtility(c, startX, startY, "MENU", KEY_START);
    }

    private void drawStick(Canvas c, float bx, float by, float ax, float ay, String caption) {
        p.setStyle(Paint.Style.FILL);
        p.setColor(0x8D111820);
        c.drawCircle(bx, by, stickR * 1.10f, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(2f, unit * 0.0032f));
        p.setColor(0xB9C5A875);
        c.drawCircle(bx, by, stickR * 1.10f, p);
        p.setColor(0x5EFFFFFF);
        p.setStrokeWidth(1f);
        c.drawCircle(bx, by, stickR * 0.72f, p);

        float knobX = bx + ax * stickR * 0.72f, knobY = by + ay * stickR * 0.72f;
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xD52B333A);
        c.drawCircle(knobX, knobY, stickR * 0.42f, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(2f, unit * 0.003f));
        p.setColor(0xFFE0C58A);
        c.drawCircle(knobX, knobY, stickR * 0.42f, p);
        text(c, caption, bx, by + stickR * 1.38f, unit * 0.020f, 0xBFE9DFC5);
    }

    private void drawButton(Canvas c, float x, float y, String label, int key, String glyph) {
        boolean down = heldPointers.containsValue(key);
        float r = buttonR * 0.91f;
        p.setStyle(Paint.Style.FILL);
        p.setColor(down ? 0xE8A8793F : 0xB51B232B);
        c.drawCircle(x, y, r, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(2f, unit * 0.004f));
        p.setColor(down ? 0xFFFFE1A2 : 0xD4C5A36C);
        c.drawCircle(x, y, r, p);
        p.setStrokeWidth(1f);
        p.setColor(0x786F777E);
        c.drawCircle(x, y, r * 0.78f, p);
        drawGlyph(c, glyph, x, y - r * 0.10f, r * 0.38f, down ? 0xFFFFFFFF : 0xFFE9DFC9);
        text(c, label, x, y + r * 0.66f, r * 0.48f, 0xFFFFE8B7);
    }

    private void drawTrigger(Canvas c, float x, float y, String label, int trigger) {
        boolean down = trigger == TRIGGER_LT ? lt > 0f : rt > 0f;
        float bw = unit * 0.115f, bh = unit * 0.052f;
        RectF box = new RectF(x - bw / 2, y - bh / 2, x + bw / 2, y + bh / 2);
        p.setStyle(Paint.Style.FILL);
        p.setColor(down ? 0xE8A8793F : 0xB51B232B);
        c.drawRoundRect(box, bh * 0.35f, bh * 0.35f, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(2f, unit * 0.003f));
        p.setColor(0xD4C5A36C);
        c.drawRoundRect(box, bh * 0.35f, bh * 0.35f, p);
        text(c, label, x, y + bh * 0.28f, bh * 0.52f, 0xFFFFE8B7);
    }

    private void drawUtility(Canvas c, float x, float y, String label, int key) {
        boolean down = heldPointers.containsValue(key);
        float bw = unit * 0.095f, bh = unit * 0.035f;
        RectF box = new RectF(x - bw / 2, y - bh / 2, x + bw / 2, y + bh / 2);
        p.setStyle(Paint.Style.FILL);
        p.setColor(down ? 0xE8A8793F : 0xA51B232B);
        c.drawRoundRect(box, bh, bh, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.5f);
        p.setColor(0xBFC5A36C);
        c.drawRoundRect(box, bh, bh, p);
        text(c, label, x, y + bh * 0.30f, bh * 0.47f, 0xFFE9DFC9);
    }

    private void drawGlyph(Canvas c, String glyph, float x, float y, float r, int color) {
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setStrokeWidth(Math.max(2f, r * 0.16f));
        p.setColor(color);
        Path path = new Path();
        if ("jump".equals(glyph)) {
            path.moveTo(x, y + r * 0.72f); path.lineTo(x, y - r * 0.65f);
            path.moveTo(x - r * 0.48f, y - r * 0.16f); path.lineTo(x, y - r * 0.65f); path.lineTo(x + r * 0.48f, y - r * 0.16f);
        } else if ("dodge".equals(glyph)) {
            path.moveTo(x - r * 0.55f, y - r * 0.45f); path.lineTo(x + r * 0.05f, y); path.lineTo(x - r * 0.55f, y + r * 0.45f);
            path.moveTo(x - r * 0.02f, y - r * 0.45f); path.lineTo(x + r * 0.58f, y); path.lineTo(x - r * 0.02f, y + r * 0.45f);
        } else if ("strike".equals(glyph)) {
            path.moveTo(x - r * 0.58f, y + r * 0.55f); path.lineTo(x + r * 0.58f, y - r * 0.55f);
            path.moveTo(x - r * 0.55f, y - r * 0.45f); path.lineTo(x + r * 0.55f, y + r * 0.45f);
        } else if ("interact".equals(glyph)) {
            path.moveTo(x - r * 0.52f, y + r * 0.35f); path.lineTo(x - r * 0.12f, y - r * 0.45f);
            path.lineTo(x + r * 0.10f, y - r * 0.12f); path.lineTo(x + r * 0.40f, y - r * 0.30f);
            path.lineTo(x + r * 0.58f, y + r * 0.05f); path.lineTo(x + r * 0.20f, y + r * 0.58f);
            path.close();
        } else if ("web".equals(glyph)) {
            path.moveTo(x, y - r * 0.65f); path.lineTo(x, y + r * 0.65f);
            path.moveTo(x - r * 0.58f, y - r * 0.34f); path.lineTo(x + r * 0.58f, y + r * 0.34f);
            path.moveTo(x + r * 0.58f, y - r * 0.34f); path.lineTo(x - r * 0.58f, y + r * 0.34f);
            path.moveTo(x - r * 0.65f, y); path.lineTo(x + r * 0.65f, y);
        } else {
            path.moveTo(x - r * 0.5f, y); path.lineTo(x + r * 0.5f, y);
        }
        c.drawPath(path, p);
    }

    private void text(Canvas c, String s, float x, float baseline, float size, int color) {
        p.setStyle(Paint.Style.FILL);
        p.setTypeface(android.graphics.Typeface.create("sans-serif-condensed", android.graphics.Typeface.BOLD));
        p.setTextAlign(Paint.Align.CENTER);
        p.setTextSize(size);
        p.setColor(color);
        c.drawText(s, x, baseline, p);
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        int action = e.getActionMasked(), index = e.getActionIndex();
        int id = e.getPointerId(index);
        boolean changed = false;

        if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
            float x = e.getX(index), y = e.getY(index);
            if (leftPointer == NONE && distance(x, y, leftBaseX, leftBaseY) <= stickR * 1.85f) {
                leftPointer = id; updateStick(true, x, y); changed = true;
            } else if (rightPointer == NONE && distance(x, y, rightBaseX, rightBaseY) <= stickR * 1.85f) {
                rightPointer = id; updateStick(false, x, y); changed = true;
            } else if (!heldPointers.containsKey(id)) {
                int code = hitControl(x, y);
                if (code != NONE) {
                    heldPointers.put(id, code);
                    if (code == TRIGGER_LT) lt = 1f;
                    else if (code == TRIGGER_RT) rt = 1f;
                    else Native.padKey(code, true);
                    changed = true;
                }
            }
        } else if (action == MotionEvent.ACTION_MOVE) {
            for (int i = 0; i < e.getPointerCount(); i++) {
                int pointer = e.getPointerId(i);
                if (pointer == leftPointer) { updateStick(true, e.getX(i), e.getY(i)); changed = true; }
                if (pointer == rightPointer) { updateStick(false, e.getX(i), e.getY(i)); changed = true; }
            }
        } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_POINTER_UP) {
            if (id == leftPointer) { leftPointer = NONE; lx = ly = 0f; changed = true; }
            if (id == rightPointer) { rightPointer = NONE; rx = ry = 0f; changed = true; }
            Integer code = heldPointers.remove(id);
            if (code != null) {
                if (code == TRIGGER_LT) lt = heldPointers.containsValue(TRIGGER_LT) ? 1f : 0f;
                else if (code == TRIGGER_RT) rt = heldPointers.containsValue(TRIGGER_RT) ? 1f : 0f;
                else if (!heldPointers.containsValue(code)) Native.padKey(code, false);
                changed = true;
            }
        } else if (action == MotionEvent.ACTION_CANCEL) {
            releaseControls(); changed = true;
        }

        if (changed) {
            Native.padAxes(lx, ly, rx, ry, lt, rt);
            invalidate();
        }
        return true;
    }

    private int hitControl(float x, float y) {
        if (hit(x, y, ltX, ltY, unit * 0.070f)) return TRIGGER_LT;
        if (hit(x, y, rtX, rtY, unit * 0.070f)) return TRIGGER_RT;
        if (hit(x, y, lbX, lbY, buttonR * 1.18f)) return KEY_LB;
        if (hit(x, y, rbX, rbY, buttonR * 1.18f)) return KEY_RB;
        if (hit(x, y, yX, yY, buttonR * 1.18f)) return KEY_Y;
        if (hit(x, y, xX, xY, buttonR * 1.18f)) return KEY_X;
        if (hit(x, y, bX, bY, buttonR * 1.18f)) return KEY_B;
        if (hit(x, y, aX, aY, buttonR * 1.18f)) return KEY_A;
        if (hit(x, y, backX, backY, unit * 0.055f)) return KEY_BACK;
        if (hit(x, y, startX, startY, unit * 0.055f)) return KEY_START;
        return NONE;
    }

    private void updateStick(boolean left, float x, float y) {
        float bx = left ? leftBaseX : rightBaseX, by = left ? leftBaseY : rightBaseY;
        float dx = (x - bx) / stickR, dy = (y - by) / stickR;
        float mag = (float)Math.sqrt(dx * dx + dy * dy);
        if (mag > 1f) { dx /= mag; dy /= mag; }
        if (left) { lx = dx; ly = dy; } else { rx = dx; ry = dy; }
    }

    private boolean hit(float x, float y, float cx, float cy, float r) {
        return distance(x, y, cx, cy) <= r;
    }

    private float distance(float x1, float y1, float x2, float y2) {
        float dx = x1 - x2, dy = y1 - y2;
        return (float)Math.sqrt(dx * dx + dy * dy);
    }

    void releaseControls() {
        for (Integer code : heldPointers.values()) {
            if (code != TRIGGER_LT && code != TRIGGER_RT && !heldPointers.containsValue(code)) {
                Native.padKey(code, false);
            }
        }
        // Send one release for each distinct held digital button.
        java.util.HashSet<Integer> keys = new java.util.HashSet<>(heldPointers.values());
        for (Integer code : keys) if (code != TRIGGER_LT && code != TRIGGER_RT) Native.padKey(code, false);
        heldPointers.clear();
        leftPointer = rightPointer = NONE;
        lx = ly = rx = ry = lt = rt = 0f;
        Native.padAxes(0f, 0f, 0f, 0f, 0f, 0f);
        invalidate();
    }

    @Override protected void onDetachedFromWindow() {
        releaseControls();
        super.onDetachedFromWindow();
    }
}
