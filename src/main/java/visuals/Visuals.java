package visuals;

import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.lwjgl.glfw.GLFW;

@Mod("visuals")
public class Visuals {
    public static KeyBinding openGui;
    public static KeyBinding zoomKey;

    public Visuals() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::clientSetup);
        MinecraftForge.EVENT_BUS.register(new ClientEvents());
    }

    private void clientSetup(FMLClientSetupEvent e) {
        openGui = new KeyBinding("Open ClickGUI", GLFW.GLFW_KEY_RIGHT_SHIFT, "Visuals");
        zoomKey = new KeyBinding("Zoom (hold)", GLFW.GLFW_KEY_C, "Visuals");
        ClientRegistry.registerKeyBinding(openGui);
        ClientRegistry.registerKeyBinding(zoomKey);

        Config.captureDefaults();
        Config.load("auto");
    }
}
