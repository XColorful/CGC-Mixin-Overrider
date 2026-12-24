package dev.xcolorful.cgcmixin.overrider.forge.compat.mythicmobs;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.compat.bukkit.BukkitForge;
import dev.xcolorful.cgcmixin.overrider.core.compat.bukkit.BukkitHelper;
import dev.xcolorful.cgcmixin.overrider.core.compat.mythicmobs.IMythicMobsBackend;
import dev.xcolorful.cgcmixin.overrider.core.compat.mythicmobs.MythicMobsHelper;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 平台侧 MythicMobs 5.x 技能调用反射实现（对应上游 MythicMobsForge），不引入编译期依赖。
 */
@NeedHumanReview
@PureAiGenerated
public final class ForgeMythicMobsBackend implements IMythicMobsBackend {

    private static final Object LOCK = new Object();
    private static volatile Api api;
    private static volatile boolean disabled;

    @Override
    public boolean isUsable() {
        if (!MythicMobsHelper.hasMythicMobs() || disabled) return false;
        return resolve() != null;
    }

    @Override
    public boolean callSkill(@Nullable String skillName, @Nullable Entity caster, @Nullable Entity trigger,
                             @Nullable Map<String, String> parameters) {
        if (skillName == null || skillName.isEmpty() || caster == null || trigger == null) return false;
        if (!MythicMobsHelper.hasMythicMobs() || disabled) return false;
        Api current = resolve();
        if (current == null) return false;
        try {
            Object mythicInst = current.instMethod.invoke(null);
            if (mythicInst == null) return false;
            Object skillManager = current.getSkillManagerMethod.invoke(mythicInst);
            if (skillManager == null) return false;
            Object skillOptional = current.getSkillMethod.invoke(skillManager, skillName);
            if (!(skillOptional instanceof Optional<?> optional)) return false;
            Object skill = optional.orElse(null);
            if (skill == null) return false;
            Object bukkitCaster = BukkitForge.forgeToBukkit(caster);
            Object bukkitTrigger = BukkitForge.forgeToBukkit(trigger);
            if (bukkitCaster == null || bukkitTrigger == null) return false;
            Object abstractCaster = current.adaptMethod.invoke(null, bukkitCaster);
            Object abstractTrigger = current.adaptMethod.invoke(null, bukkitTrigger);
            Object mythicCaster = current.getCasterMethod.invoke(skillManager, abstractCaster);
            Object triggerType = current.apiTriggerField.get(null);
            Object metadata = current.skillMetadataConstructor.newInstance(triggerType, mythicCaster, abstractTrigger);
            if (parameters != null) {
                current.parametersField.set(metadata, new HashMap<>(parameters));
            }
            current.executeMethod.invoke(skill, metadata);
            return true;
        } catch (LinkageError error) {
            disable("linkage error during skill invocation", error);
            return false;
        } catch (ReflectiveOperationException error) {
            if (error.getCause() instanceof LinkageError linkageError) {
                disable("linkage error during skill invocation", linkageError);
                return false;
            }
            logSkillFailure(skillName, error);
            return false;
        } catch (RuntimeException error) {
            logSkillFailure(skillName, error);
            return false;
        }
    }

    @Nullable
    private static Api resolve() {
        Api current = api;
        if (current != null || disabled) return current;
        synchronized (LOCK) {
            if (api != null || disabled) return api;
            try {
                ClassLoader classLoader = locateClassLoader();
                Class<?> mythicBukkit = Class.forName("io.lumine.mythic.bukkit.MythicBukkit", true, classLoader);
                Class<?> bukkitAdapter = Class.forName("io.lumine.mythic.bukkit.BukkitAdapter", true, classLoader);
                Class<?> skillManager = Class.forName("io.lumine.mythic.api.skills.SkillManager", true, classLoader);
                Class<?> skill = Class.forName("io.lumine.mythic.api.skills.Skill", true, classLoader);
                Class<?> abstractEntity = Class.forName("io.lumine.mythic.api.adapters.AbstractEntity", true, classLoader);
                Class<?> skillMetadataImpl = Class.forName("io.lumine.mythic.core.skills.SkillMetadataImpl", true, classLoader);
                Class<?> skillTriggers = Class.forName("io.lumine.mythic.core.skills.SkillTriggers", true, classLoader);
                Class<?> skillTrigger = Class.forName("io.lumine.mythic.api.skills.SkillTrigger", true, classLoader);
                Class<?> skillCaster = Class.forName("io.lumine.mythic.api.skills.SkillCaster", true, classLoader);
                Class<?> skillMetadata = Class.forName("io.lumine.mythic.api.skills.SkillMetadata", true, classLoader);
                Class<?> bukkitEntity = Class.forName("org.bukkit.entity.Entity", false, classLoader);

                Method instMethod = mythicBukkit.getMethod("inst");
                Method getSkillManagerMethod = mythicBukkit.getMethod("getSkillManager");
                Method getSkillMethod = skillManager.getMethod("getSkill", String.class);
                Method getCasterMethod = skillManager.getMethod("getCaster", abstractEntity);
                Method adaptMethod = bukkitAdapter.getMethod("adapt", bukkitEntity);
                Method executeMethod = skill.getMethod("execute", skillMetadata);
                Field apiTriggerField = skillTriggers.getField("API");
                Constructor<?> skillMetadataConstructor = skillMetadataImpl.getConstructor(skillTrigger, skillCaster, abstractEntity);
                Field parametersField = accessibleDeclaredField(skillMetadataImpl, "parameters");
                api = new Api(instMethod, getSkillManagerMethod, getSkillMethod, getCasterMethod, adaptMethod,
                        executeMethod, apiTriggerField, skillMetadataConstructor, parametersField);
                return api;
            } catch (ClassNotFoundException | NoSuchMethodException | NoSuchFieldException error) {
                disable("API structure not supported", error);
            } catch (RuntimeException error) {
                disable("API structure not supported", error);
            } catch (LinkageError error) {
                disable("linkage error while loading API", error);
            }
            return null;
        }
    }

    private static ClassLoader locateClassLoader() {
        ClassLoader pluginLoader = BukkitHelper.getPluginClassLoader(MythicMobsHelper.PLUGIN_NAME);
        if (pluginLoader != null) return pluginLoader;
        ClassLoader contextLoader = Thread.currentThread().getContextClassLoader();
        if (contextLoader != null) return contextLoader;
        return ForgeMythicMobsBackend.class.getClassLoader();
    }

    private static Field accessibleDeclaredField(Class<?> type, String name) throws NoSuchFieldException {
        Field field = type.getDeclaredField(name);
        if (!field.trySetAccessible()) {
            throw new NoSuchFieldException("Field is not accessible: " + type.getName() + "." + name);
        }
        return field;
    }

    private static void disable(String reason, Throwable error) {
        synchronized (LOCK) {
            if (disabled) return;
            disabled = true;
            CgcmOverrider.LOGGER.warn("[cgcmoverrider] MythicMobs integration disabled: {}", reason, error);
        }
    }

    private static void logSkillFailure(String skillName, Throwable error) {
        CgcmOverrider.LOGGER.warn("[cgcmoverrider] Failed to execute MythicMobs skill '{}'", skillName, error);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static final class Api {
        private final Method instMethod;
        private final Method getSkillManagerMethod;
        private final Method getSkillMethod;
        private final Method getCasterMethod;
        private final Method adaptMethod;
        private final Method executeMethod;
        private final Field apiTriggerField;
        private final Constructor<?> skillMetadataConstructor;
        private final Field parametersField;

        private Api(Method instMethod, Method getSkillManagerMethod, Method getSkillMethod, Method getCasterMethod,
                    Method adaptMethod, Method executeMethod, Field apiTriggerField,
                    Constructor<?> skillMetadataConstructor, Field parametersField) {
            this.instMethod = instMethod;
            this.getSkillManagerMethod = getSkillManagerMethod;
            this.getSkillMethod = getSkillMethod;
            this.getCasterMethod = getCasterMethod;
            this.adaptMethod = adaptMethod;
            this.executeMethod = executeMethod;
            this.apiTriggerField = apiTriggerField;
            this.skillMetadataConstructor = skillMetadataConstructor;
            this.parametersField = parametersField;
        }
    }
}
