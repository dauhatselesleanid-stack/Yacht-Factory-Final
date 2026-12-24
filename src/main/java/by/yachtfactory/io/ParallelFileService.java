package by.yachtfactory.io;

import by.yachtfactory.model.Yacht;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

public class ParallelFileService {
    private final YachtFileService fileService;

    public ParallelFileService(YachtFileService fileService) {
        this.fileService = fileService;
    }

    public void writeJsonAndXml(List<Yacht> yachts) {
        writeJsonAndXml(yachts, null, null);
    }

    public void writeJsonAndXml(List<Yacht> yachts, Path jsonPath, Path xmlPath) {
        AtomicReference<RuntimeException> error = new AtomicReference<>();

        Thread jsonThread = new Thread(() -> run(() -> {
            if (jsonPath == null) {
                fileService.writeJson(yachts);
            } else {
                fileService.writeJson(yachts, jsonPath);
            }
        }, error));
        Thread xmlThread = new Thread(() -> run(() -> {
            if (xmlPath == null) {
                fileService.writeXml(yachts);
            } else {
                fileService.writeXml(yachts, xmlPath);
            }
        }, error));

        runParallel(jsonThread, xmlThread, error);
    }

    public ParallelReadResult readJsonAndXml() {
        return readJsonAndXml(null, null);
    }

    public ParallelReadResult readJsonAndXml(Path jsonPath, Path xmlPath) {
        AtomicReference<RuntimeException> error = new AtomicReference<>();
        AtomicReference<List<Yacht>> jsonYachts = new AtomicReference<>();
        AtomicReference<List<Yacht>> xmlYachts = new AtomicReference<>();

        Thread jsonThread = new Thread(() -> run(() -> jsonYachts.set(
                jsonPath == null ? fileService.readJson() : fileService.readJson(jsonPath)), error));
        Thread xmlThread = new Thread(() -> run(() -> xmlYachts.set(
                xmlPath == null ? fileService.readXmlDom() : fileService.readXmlDom(xmlPath)), error));

        runParallel(jsonThread, xmlThread, error);
        return new ParallelReadResult(jsonYachts.get(), xmlYachts.get());
    }

    private void runParallel(Thread first, Thread second, AtomicReference<RuntimeException> error) {
        first.start();
        second.start();

        try {
            first.join();
            second.join();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Операция прервана", exception);
        }

        if (error.get() != null) {
            throw error.get();
        }
    }

    private void run(Runnable operation, AtomicReference<RuntimeException> error) {
        try {
            operation.run();
        } catch (RuntimeException exception) {
            error.compareAndSet(null, exception);
        }
    }

    public record ParallelReadResult(List<Yacht> jsonYachts, List<Yacht> xmlYachts) {
    }
}
