package com.qa.core.driver;

import com.qa.core.config.Timeouts;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.DirectoryNotEmptyException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.stream.Stream;
import org.openqa.selenium.HasDownloads;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Files downloaded by one browser. Each browser has its own folder in {@code target/downloads}, so
 * parallel tests cannot read each other's files.
 *
 * <p>A local browser saves straight to that folder. A Grid browser saves on its node, which this
 * machine cannot see, so the file is copied from the node through Selenium.
 */
public final class Downloads {

  private static final Path ROOT = Path.of("target", "downloads");

  private final Path directory;
  private final boolean onGrid;

  Downloads(boolean onGrid) {
    this.directory = ROOT.resolve(UUID.randomUUID().toString()).toAbsolutePath();
    this.onGrid = onGrid;
    try {
      Files.createDirectories(directory);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot create " + directory, e);
    }
  }

  Path directory() {
    return directory;
  }

  /** Waits until the browser has finished downloading the file, then returns its text. */
  public String readText(WebDriver driver, String fileName) {
    Path file = directory.resolve(fileName);
    return new WebDriverWait(driver, Timeouts.MEDIUM)
        .withMessage(() -> "Waiting for the downloaded file " + fileName)
        .until(
            ignored -> {
              try {
                if (onGrid) {
                  copyFromNode((HasDownloads) driver, fileName);
                }
                return isComplete(file) ? Files.readString(file) : null;
              } catch (IOException e) {
                throw new UncheckedIOException("Cannot read " + file, e);
              }
            });
  }

  private void copyFromNode(HasDownloads driver, String fileName) throws IOException {
    boolean ready =
        driver.getDownloadedFiles().stream()
            .anyMatch(file -> file.getName().equals(fileName) && file.getSize() > 0);
    if (ready) {
      driver.downloadFile(fileName, directory);
    }
  }

  /** Firefox creates an empty file first and writes to a {@code .part} file next to it. */
  private boolean isComplete(Path file) throws IOException {
    if (!Files.exists(file) || Files.size(file) == 0) {
      return false;
    }
    try (Stream<Path> files = Files.list(directory)) {
      return files.noneMatch(other -> other.toString().endsWith(".part"));
    }
  }

  /** Most tests download nothing. Downloaded files stay, to help find out why a test failed. */
  void deleteDirectoryIfEmpty() {
    try {
      Files.deleteIfExists(directory);
    } catch (DirectoryNotEmptyException e) {
      // Keep the downloaded files.
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot delete " + directory, e);
    }
  }
}
