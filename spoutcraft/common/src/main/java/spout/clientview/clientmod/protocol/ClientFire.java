package spout.clientview.clientmod.protocol;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import org.jspecify.annotations.Nullable;

public interface ClientFire {
    interface LocalContact {
        void spout$touchFire(@Nullable FireAppearance appearance);
        @Nullable FireAppearance spout$predictedFire();
    }

    static @Nullable FireAppearance appearance(Entity entity) {
        var confirmed = ((ClientFire) entity).spout$getFire();
        if (confirmed == null && entity instanceof LocalContact local) return local.spout$predictedFire();
        return confirmed;
    }

    @Nullable FireAppearance spout$getFire();
    void spout$setFire(@Nullable FireAppearance appearance);

    static TextureAtlasSprite sprite(TextureAtlasSprite vanilla, Identifier texture) {
        var sprite = Minecraft.getInstance().getAtlasManager().get(new SpriteId(vanilla.atlasLocation(), texture));
        return sprite.contents().name().equals(MissingTextureAtlasSprite.getLocation()) ? vanilla : sprite;
    }
}
