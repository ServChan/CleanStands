package org.lts.cleanstands.render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;

public final class CachedText implements FormattedCharSequence {
    private static final int SLOTS = 4;
    private static final int KIND_TEXT = 0;
    private static final int KIND_OUTLINE = 1;

    private static int fontGeneration;

    private final FormattedCharSequence delegate;
    private final boolean cacheable;
    private final boolean blank;
    private int widthGeneration = -1;
    private int width;
    private int preparedGeneration = -1;
    private final Key[] keys = new Key[SLOTS];
    private final Font.PreparedText[] prepared = new Font.PreparedText[SLOTS];
    private int nextSlot;

    private CachedText(FormattedCharSequence delegate) {
        this.delegate = delegate;
        boolean[] dynamic = new boolean[1];
        boolean[] visible = new boolean[1];
        delegate.accept((index, style, codePoint) -> {
            visible[0] = true;
            if (style.isObfuscated() || !(style.getFont() instanceof FontDescription.Resource)) {
                dynamic[0] = true;
                return false;
            }
            return true;
        });
        this.cacheable = !dynamic[0];
        this.blank = !visible[0];
    }

    public static CachedText of(FormattedCharSequence sequence) {
        return sequence instanceof CachedText cached ? cached : new CachedText(sequence);
    }

    public static void wrapAll(FormattedCharSequence[] lines) {
        for (int i = 0; i < lines.length; i++) {
            FormattedCharSequence line = lines[i];
            if (line != null && !(line instanceof CachedText)) {
                lines[i] = new CachedText(line);
            }
        }
    }

    public static void invalidateFonts() {
        fontGeneration++;
    }

    public static int componentWidth(Font font, FormattedText text, Operation<Integer> original) {
        if (text instanceof StableComponent stable && stable.cleanstands$isStable()) {
            if (stable.cleanstands$widthGeneration() != fontGeneration) {
                stable.cleanstands$setWidth(original.call(font, text), fontGeneration);
            }
            return stable.cleanstands$width();
        }
        return original.call(font, text);
    }

    public static FormattedCharSequence componentText(Component component, Operation<FormattedCharSequence> original) {
        FormattedCharSequence sequence = original.call(component);
        if (component instanceof StableComponent stable && stable.cleanstands$isStable()) {
            CachedText cached = stable.cleanstands$cachedText();
            if (cached == null || cached.delegate != sequence) {
                cached = new CachedText(sequence);
                stable.cleanstands$setCachedText(cached);
            }
            return cached;
        }
        return sequence;
    }

    public FormattedCharSequence delegate() {
        return delegate;
    }

    public boolean isBlank() {
        return blank;
    }

    @Override
    public boolean accept(FormattedCharSink sink) {
        return delegate.accept(sink);
    }

    public int width(Font font, Operation<Integer> original) {
        if (!cacheable) {
            return original.call(font, delegate);
        }
        if (widthGeneration != fontGeneration) {
            width = original.call(font, delegate);
            widthGeneration = fontGeneration;
        }
        return width;
    }

    public Font.PreparedText prepareText(Font font, float x, float y, int color, boolean dropShadow, boolean includeEmpty,
                                         int backgroundColor, Operation<Font.PreparedText> original) {
        if (!cacheable) {
            return original.call(font, delegate, x, y, color, dropShadow, includeEmpty, backgroundColor);
        }
        int flags = KIND_TEXT | (dropShadow ? 2 : 0) | (includeEmpty ? 4 : 0);
        int slot = find(x, y, color, backgroundColor, flags);
        if (slot >= 0) {
            RenderStats.textReused++;
            return prepared[slot];
        }
        RenderStats.textBuilt++;
        Font.PreparedText text = original.call(font, delegate, x, y, color, dropShadow, includeEmpty, backgroundColor);
        store(new Key(x, y, color, backgroundColor, flags), text);
        return text;
    }

    public Font.PreparedText prepareOutline(Font font, float x, float y, int outlineColor, Operation<Font.PreparedText> original) {
        if (!cacheable) {
            return original.call(font, delegate, x, y, outlineColor);
        }
        int slot = find(x, y, outlineColor, 0, KIND_OUTLINE);
        if (slot >= 0) {
            RenderStats.textReused++;
            return prepared[slot];
        }
        RenderStats.textBuilt++;
        Font.PreparedText text = original.call(font, delegate, x, y, outlineColor);
        store(new Key(x, y, outlineColor, 0, KIND_OUTLINE), text);
        return text;
    }

    private int find(float x, float y, int color, int backgroundColor, int flags) {
        if (preparedGeneration != fontGeneration) {
            for (int i = 0; i < SLOTS; i++) {
                keys[i] = null;
                prepared[i] = null;
            }
            preparedGeneration = fontGeneration;
            nextSlot = 0;
            return -1;
        }
        for (int i = 0; i < SLOTS; i++) {
            Key key = keys[i];
            if (key != null && key.matches(x, y, color, backgroundColor, flags)) {
                return i;
            }
        }
        return -1;
    }

    private void store(Key key, Font.PreparedText text) {
        int slot = nextSlot;
        keys[slot] = key;
        prepared[slot] = text;
        nextSlot = (slot + 1) % SLOTS;
    }

    private record Key(float x, float y, int color, int backgroundColor, int flags) {
        boolean matches(float x, float y, int color, int backgroundColor, int flags) {
            return Float.floatToIntBits(this.x) == Float.floatToIntBits(x)
                    && Float.floatToIntBits(this.y) == Float.floatToIntBits(y)
                    && this.color == color
                    && this.backgroundColor == backgroundColor
                    && this.flags == flags;
        }
    }
}
