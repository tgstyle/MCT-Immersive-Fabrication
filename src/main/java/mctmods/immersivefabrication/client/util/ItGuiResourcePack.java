package mctmods.immersivefabrication.client.util;

import mctmods.immersivefabrication.ImmersiveFabrication;

import com.google.common.collect.ImmutableSet;
import net.minecraft.client.resources.AbstractResourcePack;
import mcp.MethodsReturnNonnullByDefault;

import javax.annotation.ParametersAreNonnullByDefault;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class ItGuiResourcePack extends AbstractResourcePack {
    private static final String ROOT = "/ifab_it_pack/";
    private static final String TEXTURES = "assets/immersivetech/textures/gui/";
    private static final String[] TEXTURE_NAMES = {"advanced_coke_oven", "boiler_liquid", "boiler_solid", "boiler_tank", "distiller", "solar", "solar_melter", "melting_crucible", "single_item", "valve", "timer"};
    private static final Set<String> DOMAINS = ImmutableSet.of("immersivetech");
    private final Map<String, String> files = new HashMap<>();

    public ItGuiResourcePack() {
        super(new File(ImmersiveFabrication.MODID));
        files.put("pack.mcmeta", ROOT + "pack.mcmeta");
        for (String name : TEXTURE_NAMES) { files.put(TEXTURES + name + ".png", ROOT + TEXTURES + name + ".png"); }
    }

    @Override protected InputStream getInputStreamByName(String name) throws IOException {
        String path = files.get(name);
        InputStream stream = path == null ? null : ImmersiveFabrication.class.getResourceAsStream(path);
        if (stream == null) { throw new IOException(name); }
        return stream;
    }

    @Override protected boolean hasResourceName(String name) {
        return files.containsKey(name);
    }

    @Override public Set<String> getResourceDomains() {
        return DOMAINS;
    }

    @Override public String getPackName() {
        return "ImmersiveFabrication IT GUI";
    }
}
