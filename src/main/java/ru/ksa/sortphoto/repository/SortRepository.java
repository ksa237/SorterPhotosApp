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
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Repository
public class SortRepository {

    final private String STRING_SORT_PATH = "sort_result";

    final private Pattern IMG_PATTERN = Pattern.compile("^IMG_\\d{8}_.*\\.jpg$");
    final private Pattern VID_PATTERN = Pattern.compile("^VID_\\d{8}_.*\\.mp4$");
    final private Pattern IMG_WA_PATTERN = Pattern.compile("^IMG-\\d{8}-WA.*\\.jpg$");
    final private Pattern VID_WA_PATTERN = Pattern.compile("^VID-\\d{8}-WA.*\\.mp4$");
    final private Pattern CUT_IMG_PATTERN = Pattern.compile("^\\d{8}_.*\\.jpg$");
    final private Pattern CUT_VID_PATTERN = Pattern.compile("^\\d{8}_.*\\.mp4$");
    final private Pattern WIN_IMG_PATTERN = Pattern.compile("^WIN_\\d{8}_.*\\.jpg$");
    final private Pattern WIN_VID_PATTERN = Pattern.compile("^WIN_\\d{8}_.*\\.mp4$");

//    ^ — начало строки;
//    IMG- — буквальное совпадение;
//    \\d{8} — ровно 8 цифр (YYYYMMDD);
//    - — дефис;
//    .* — любые символы (0 или более);
//    \\.jpg — буквальное совпадение .jpg (точка экранирована);
//    $ — конец строки.

    /// IMG-20231016-WA0020.jpg
    /// VID-20240220-WA0056.mp4
    /// 20230927_133337.jpg
    /// IMG_20230101_202259.jpg
    /// VID_20230103_151252.mp4
    /// WIN_20230819_17_26_06_Pro.jpg
    /// WIN_20230819_17_26_12_Pro.mp4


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

                String monthStr = "";
                String yearStr = "";

                /// ///////////////////////////////////////////////////////////////////////
                /// разбор реквизитов на основе имени файла
                String filename = path.getFileName().toString();
                List<String> partsDate = returnPartsOfDate(filename);

                if (partsDate.isEmpty()) {

                    /// ////////////////////////////////////////////////////////////////////////
                    /// разбор реквизитов на основе аттрибутов файла
                    /// но файл может быть перекопирован, тогда дата создания, изменения - некорректная
                    ///////////////////////////////////////////////////////////////////////////
                    FileTime modifiedDate = attr.lastModifiedTime();

                    Instant instant = modifiedDate.toInstant();
                    LocalDateTime localDateTime = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());

                    DateTimeFormatter monthFormatter = DateTimeFormatter.ofPattern("MM");
                    DateTimeFormatter yearFormatter = DateTimeFormatter.ofPattern("yyyy");

                    yearStr = localDateTime.format(yearFormatter);
                    monthStr = localDateTime.format(monthFormatter); // "01", "02", ..., "12"


                } else {

                    yearStr = partsDate.get(0);
                    monthStr = partsDate.get(1);
                }

                if (yearStr.isEmpty() || monthStr.isEmpty()) {
                    continue;
                }

                Path preTargetDir = sortDir.resolve(yearStr);
                Path targetDir = preTargetDir.resolve(monthStr);

                if (!Files.exists(targetDir))
                    Files.createDirectories(targetDir);

                Files.move(path, targetDir.resolve(filename));

            }


        } catch (IOException e) {
            throw new RuntimeException(e);
        }


    }

    private List<String> returnPartsOfDate(String filename) {

        List<String> parts = new ArrayList<>();
        if (IMG_PATTERN.matcher(filename).matches()) {
            /// IMG_20230101_202259.jpg
            parts.add(filename.substring(4, 8)); //year
            parts.add(filename.substring(8, 10)); //month
        } else if (VID_PATTERN.matcher(filename).matches()) {
            /// VID_20230103_151252.mp4
            parts.add(filename.substring(4, 8)); //year
            parts.add(filename.substring(8, 10)); //month
        } else if (IMG_WA_PATTERN.matcher(filename).matches()) {
            /// IMG-20231016-WA0020.jpg
            parts.add(filename.substring(4, 8)); //year
            parts.add(filename.substring(8, 10)); //month
        } else if (VID_WA_PATTERN.matcher(filename).matches()) {
            /// VID-20240220-WA0056.mp4
            parts.add(filename.substring(4, 8)); //year
            parts.add(filename.substring(8, 10)); //month
        } else if (CUT_IMG_PATTERN.matcher(filename).matches()) {
            /// 20230927_133337.jpg
            parts.add(filename.substring(0, 4)); //year
            parts.add(filename.substring(4, 6)); //month
        } else if (CUT_VID_PATTERN.matcher(filename).matches()) {
            /// 20230927_133337.mp4
            parts.add(filename.substring(0, 4)); //year
            parts.add(filename.substring(4, 6)); //month
        }else if (WIN_IMG_PATTERN.matcher(filename).matches()) {
            /// WIN_20230819_17_26_06_Pro.jpg
            parts.add(filename.substring(4, 8)); //year
            parts.add(filename.substring(8, 10)); //month
        } else if (WIN_VID_PATTERN.matcher(filename).matches()) {
            /// WIN_20230819_17_26_12_Pro.mp4
            parts.add(filename.substring(4, 8)); //year
            parts.add(filename.substring(8, 10)); //month
        }

        return parts;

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
