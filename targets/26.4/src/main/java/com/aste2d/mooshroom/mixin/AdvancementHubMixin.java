package com.aste2d.mooshroom.mixin;
import com.aste2d.mooshroom.HubRegistryAccess;
import net.minecraft.advancements.*;
import net.minecraft.resources.Identifier;
import net.minecraft.server.ServerAdvancementManager;
import org.spongepowered.asm.mixin.*;
import java.util.Map;
@Mixin(ServerAdvancementManager.class)
public abstract class AdvancementHubMixin implements HubRegistryAccess {
    @Shadow @Final @Mutable private Map<Identifier,AdvancementHolder> advancements;
    @Shadow @Final private AdvancementTree tree;
    @Override public void aste$replace(Map<Identifier,Advancement> entries) {
        var updated=new java.util.LinkedHashMap<Identifier,AdvancementHolder>();
        entries.forEach((id,value)->updated.put(id,new AdvancementHolder(id,value)));
        advancements=Map.copyOf(updated);
        tree.clear();tree.addAll(advancements.values());tree.repositionNodes();
    }
}
