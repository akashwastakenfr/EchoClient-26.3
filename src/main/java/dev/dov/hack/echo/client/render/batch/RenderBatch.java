package dev.dov.hack.echo.client.render.batch;

import dev.dov.hack.echo.client.gfx.command.CommandEncoder;
import dev.dov.hack.echo.client.gfx.command.RenderPass;

public interface RenderBatch {
    
    default void prepare(CommandEncoder encoder) {}

    
    default void reset() {}

    /**
     * True when this batch queued work for the current frame. Frame pipelines
     * skip their render pass entirely when no batch has content.
     */
    default boolean hasContent() {
        return false;
    }

    void draw(CommandEncoder encoder, RenderPass pass);

    void destroy();
}
