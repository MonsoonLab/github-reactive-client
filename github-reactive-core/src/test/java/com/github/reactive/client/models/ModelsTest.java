package com.github.reactive.client.models;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.io.File;
import java.lang.reflect.Modifier;
import java.net.URISyntaxException;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModelsTest {
    private final ObjectMapper mapper = JsonMapper.builder().addModule(new JavaTimeModule()).build();

    /** Finds all model classes, so that new ones are tested without changing this test. */
    static Stream<Class<?>> models() throws URISyntaxException {
        File classes = new File(User.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        File[] files = new File(classes, User.class.getPackageName().replace('.', '/')).listFiles();
        return Arrays.stream(Objects.requireNonNull(files))
                .map(file -> file.getName().replace(".class", ""))
                .map(name -> load(User.class.getPackageName() + "." + name));
    }

    private static Class<?> load(String name) {
        try {
            return Class.forName(name);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Object sample(Class<?> type) throws ReflectiveOperationException {
        if (type == String.class) {
            return "text";
        } else if (type == Integer.class) {
            return 1;
        } else if (type == Long.class) {
            return 2L;
        } else if (type == Double.class) {
            return 1.5;
        } else if (type == Boolean.class) {
            return true;
        } else if (type == Instant.class) {
            return Instant.EPOCH;
        } else if (type == List.class) {
            return List.of();
        } else if (type == Map.class) {
            return Map.of();
        }
        return type.getDeclaredConstructor().newInstance();
    }

    @ParameterizedTest
    @MethodSource("models")
    void keepsPropertiesAndUsesGitHubNames(Class<?> model) throws Exception {
        assertTrue(Modifier.isPublic(model.getModifiers()));
        Object bean = sample(model);
        for (PropertyDescriptor property : Introspector.getBeanInfo(model, Object.class).getPropertyDescriptors()) {
            if (property.getWriteMethod() != null) {
                Object value = sample(property.getPropertyType());
                property.getWriteMethod().invoke(bean, value);
                assertSame(value, property.getReadMethod().invoke(bean), property.getName());
            }
        }
        JsonNode json = mapper.valueToTree(bean);
        assertEquals(json, mapper.valueToTree(mapper.treeToValue(json, model)));
        json.fieldNames().forEachRemaining(name -> assertTrue(name.matches("[a-z_]+"), name));
    }

    @Test
    void shortensCommitMessage() {
        Commit commit = new Commit();
        assertNull(commit.getMessage());
        commit.setCommit(new Commit.CommitDetails());
        commit.getCommit().setMessage("m");
        assertEquals("m", commit.getMessage());
    }

    @Test
    void decodesContent() {
        Content content = new Content();
        assertThrows(IllegalStateException.class, content::decodeBytes);

        content.setContent("SMOp\nbGxv\n");
        content.setEncoding("none");
        assertThrows(IllegalStateException.class, content::decodeText);

        content.setEncoding("base64");
        assertEquals("Héllo", content.decodeText());
        assertArrayEquals(new byte[] {72, (byte) 0xC3, (byte) 0xA9, 108, 108, 111}, content.decodeBytes());
    }
}
