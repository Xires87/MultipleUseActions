package net.fryc.frycmua.screen.widget;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.widget.GridWidget;
import net.minecraft.util.Identifier;

public class AutoDrawOnTopGridWidget extends GridWidget implements Drawable {

    private static final Identifier TEXT_FIELD_TEXTURE = Identifier.ofVanilla("widget/text_field");

    public float zMatrixModifier = 1.0F;
    public boolean visible = true;

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        if(this.visible) {
            context.getMatrices().push();
            context.getMatrices().translate(0.0F, 0.0F, this.zMatrixModifier);
            context.drawGuiTexture(
                    TEXT_FIELD_TEXTURE,
                    this.getX(),
                    this.getY(),
                    this.getWidth(),
                    this.getHeight()
            );

            this.forEachChild(child -> child.render(context, mouseX, mouseY, delta));
            context.getMatrices().pop();
        }
    }
}
