package com.example.calculator;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.RectF;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.TypedValue;

import androidx.appcompat.widget.AppCompatTextView;

public class AutoResizeTextView extends AppCompatTextView {
    // Minimum text size for this text view
    private float mMinTextSize;
    // Text view line spacing multiplier
    private float mSpacingMult = 1.0f;
    // Text view additional line spacing
    private float mSpacingAdd = 0.0f;
    // Text view line spacing
    private float mLineSpacing = 0.0f;
    // Add this constructor
    public AutoResizeTextView(Context context) {
        this(context, null);
    }

    // Add this constructor
    public AutoResizeTextView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    // Add this constructor
    public AutoResizeTextView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        
        // Get the attributes we need
        TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.AutoResizeTextView);
        mMinTextSize = a.getDimension(R.styleable.AutoResizeTextView_minTextSize, 10f);
        a.recycle();
        
        // Default minimum text size to 1/3 of the current text size
        if (mMinTextSize <= 0) {
            mMinTextSize = getTextSize() / 3;
        }
    }

    /**
     * Set the minimum text size for this view.
     * @param minTextSize The minimum text size in scaled pixels.
     */
    public void setMinTextSize(float minTextSize) {
        mMinTextSize = minTextSize;
        requestLayout();
        invalidate();
    }

    @Override
    protected void onTextChanged(CharSequence text, int start, int before, int after) {
        super.onTextChanged(text, start, before, after);
        adjustTextSize(text.toString());
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w != oldw || h != oldh) {
            adjustTextSize(getText().toString());
        }
    }

    /**
     * Resize the text size with a default min text size
     */
    private void adjustTextSize(String text) {
        if (TextUtils.isEmpty(text)) return;
        
        int targetWidth = getWidth() - getPaddingLeft() - getPaddingRight();
        int targetHeight = getHeight() - getPaddingTop() - getPaddingBottom();
        if (targetWidth <= 0 || targetHeight <= 0) return;

        float textSize = getTextSize();
        float minTextSize = mMinTextSize;
        float maxTextSize = textSize;
        
        // Use a text view to measure the text bounds
        RectF bounds = new RectF();
        while (true) {
            // Set the text size and get the measured width and height
            setTextSize(TypedValue.COMPLEX_UNIT_PX, textSize);
            getPaint().getTextBounds(text, 0, text.length(), new android.graphics.Rect());
            
            // Get the text bounds
            float textWidth = getPaint().measureText(text);
            float textHeight = getPaint().getTextSize();
            
            // Check if the text fits within the view's bounds
            if (textWidth < targetWidth && textHeight < targetHeight) {
                // Text fits, try a larger size
                if (textSize == maxTextSize) break;
                minTextSize = textSize;
                if (maxTextSize - minTextSize < 2) {
                    break;
                }
                textSize = (minTextSize + maxTextSize) / 2;
            } else {
                // Text doesn't fit, try a smaller size
                maxTextSize = textSize;
                if (maxTextSize - minTextSize < 2) {
                    textSize = minTextSize;
                    setTextSize(TypedValue.COMPLEX_UNIT_PX, textSize);
                    break;
                }
                textSize = (minTextSize + maxTextSize) / 2;
            }
        }
        
        // Ensure the text is not too small
        if (textSize < mMinTextSize) {
            textSize = mMinTextSize;
            setTextSize(TypedValue.COMPLEX_UNIT_PX, textSize);
        }
    }

    @Override
    public void setLineSpacing(float add, float mult) {
        super.setLineSpacing(add, mult);
        mLineSpacing = add;
    }
}
