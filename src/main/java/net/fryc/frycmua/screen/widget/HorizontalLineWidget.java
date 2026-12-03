package net.fryc.frycmua.screen.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class HorizontalLineWidget extends ClickableWidget {

    private final int color;

    public HorizontalLineWidget(int width, int color) {
        this(0, 0, width, color);
    }

    public HorizontalLineWidget(int x, int y, int width, int color) {
        super(x, y, width, 2, Text.empty());
        this.color = color;
    }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
        context.drawBorder(this.getX(), this.getY(), this.getWidth(), this.getHeight(), this.color);
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return false;
    }
}
