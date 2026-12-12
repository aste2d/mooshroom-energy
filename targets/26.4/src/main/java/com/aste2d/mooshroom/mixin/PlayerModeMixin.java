package com.aste2d.mooshroom.mixin;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(ServerPlayer.class)
public abstract class PlayerModeMixin {
    @Inject(method="setGameMode",at=@At("RETURN"))
    private void aste$refreshTooltips(GameType mode,CallbackInfoReturnable<Boolean> cir) {
        if(cir.getReturnValue()) ((ServerPlayer)(Object)this).containerMenu.sendAllDataToRemote();
    }
    @org.spongepowered.asm.mixin.Shadow private String language;
    @org.spongepowered.asm.mixin.Unique private boolean aste$languageChanged;
    @Inject(method="updateOptions",at=@At("HEAD"))
    private void aste$captureLanguage(net.minecraft.server.level.ClientInformation options,org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
        aste$languageChanged=!java.util.Objects.equals(language,options.language());
    }
    @Inject(method="updateOptions",at=@At("TAIL"))
    private void aste$refreshLanguage(net.minecraft.server.level.ClientInformation options,org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
        var player=(ServerPlayer)(Object)this;
        if(aste$languageChanged && player.connection!=null && player.getAdvancements()!=null)
            com.aste2d.mooshroom.LanguageRefresh.refresh(player);
    }
}
