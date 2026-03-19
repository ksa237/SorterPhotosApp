package ru.ksa.sortphoto.repository;


import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Repository
public class SortRepository {

    final private String STRING_SORT_PATH = "sort_result";

    public void processAllPhotoFromPath(String stringPhotoPath) {

        Path pathPhoto = Path.of(stringPhotoPath);
        boolean isExistPhotoPath = Files.exists(pathPhoto);

        if (!isExistPhotoPath) {
            return;
        }

        Path sortDir = pathPhoto.resolve(STRING_SORT_PATH);
        try (DirectoryStream<Path> files = Files.newDirectoryStream(pathPhoto)) {

            boolean isExistSortDir = Files.exists(sortDir);
            if (!isExistSortDir) {
                Files.createDirectory(sortDir);
            }

            int count = 0;
            for (Path path : files) {
                count++;
                moveAllToSortDir(path, sortDir);
            }

            //теперь все файлы в папке /sort_result

        } catch (IOException e) {
            throw new RuntimeException(e);
        }


        try (DirectoryStream<Path> listOfFiles = Files.newDirectoryStream(sortDir)) {

            for (Path path : listOfFiles) {

                BasicFileAttributes attr = Files.readAttributes(path, BasicFileAttributes.class);
                if (!attr.isRegularFile())
                    continue;

                FileTime modifiedDate = attr.lastModifiedTime();
                //нужно выделить две части : номер месяца, номер года

                Instant instant = modifiedDate.toInstant();
                LocalDateTime localDateTime = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());

                DateTimeFormatter monthFormatter = DateTimeFormatter.ofPattern("MM");
                DateTimeFormatter yearFormatter = DateTimeFormatter.ofPattern("yyyy");

                String monthStr = localDateTime.format(monthFormatter); // "01", "02", ..., "12"
                String yearStr = localDateTime.format(yearFormatter);

                Path preTargetDir = sortDir.resolve(yearStr);
                Path targetDir = preTargetDir.resolve(monthStr);

                if (!Files.exists(targetDir))
                    Files.createDirectories(targetDir);

                String filename = path.getFileName().toString();
                Files.move(path, targetDir.resolve(filename));
            }


        } catch (IOException e) {
            throw new RuntimeException(e);
        }


    }

    private void moveAllToSortDir(Path originPath, Path sortDir) throws IOException {

        //проверяем файл или каталог
        //если каталог вызов рекурсивно
        //если файл, то перемещаем все в папку сортировки

        if (Files.isDirectory(originPath)) {
            DirectoryStream<Path> filesBelow = Files.newDirectoryStream(originPath);
            for (Path path : filesBelow) {
                moveAllToSortDir(path, sortDir);
            }
        } else {
            Path filename = originPath.getFileName();
            Files.move(originPath, sortDir.resolve(filename), StandardCopyOption.REPLACE_EXISTING);
        }

    }
}
