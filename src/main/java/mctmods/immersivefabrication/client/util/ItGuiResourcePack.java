package mctmods.immersivefabrication.client.util;

import mctmods.immersivefabrication.ImmersiveFabrication;

import com.google.common.collect.ImmutableSet;
import net.minecraft.client.resources.AbstractResourcePack;
import mcp.MethodsReturnNonnullByDefault;

import javax.annotation.ParametersAreNonnullByDefault;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Set;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class ItGuiResourcePack extends AbstractResourcePack {
    private static final String ROOT = "/ifab_it_pack/";
    private static final Set<String> DOMAINS = ImmutableSet.of("immersivetech");

    public ItGuiResourcePack() {
        super(new File(ImmersiveFabrication.MODID));
    }

    @Override protected InputStream getInputStreamByName(String name) throws IOException {
        InputStream stream = ImmersiveFabrication.class.getResourceAsStream(ROOT + name);
        if (stream == null) { throw new IOException(name); }
        return stream;
    }

    @Override protected boolean hasResourceName(String name) {
        return ImmersiveFabrication.class.getResource(ROOT + name) != null;
    }

    @Override public Set<String> getResourceDomains() {
        return DOMAINS;
    }

    @Override public String getPackName() {
        return "ImmersiveFabrication IT GUI";
    }
}
