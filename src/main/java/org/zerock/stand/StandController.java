package org.zerock.stand;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Controller
public class StandController {
    private final StandRepository repository;

    private static final Path UPLOAD_DIR =
            Path.of("uploads").toAbsolutePath().normalize();

    private static final long MAX_IMAGE_SIZE = 5L * 1024 * 1024;

    public StandController(StandRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/")
    public String home() { return "redirect:/stands"; }

    @GetMapping("/stands")
    public String list(Model model) {
        model.addAttribute("stands", repository.findAllByOrderByStoryPartAscNameAscIdAsc());
        return "stands/list";
    }

    @GetMapping("/stands/new")
    public String createForm(Model model) {
        return form(model, null, "", "", 3, "", null);
    }

    @PostMapping({"/stands", "/stands/{id}/edit"})
    public String save(@PathVariable(name = "id", required = false) Long id,
                       @RequestParam("name") String name,
                       @RequestParam("userName") String userName,
                       @RequestParam("storyPart") String storyPart,
                       @RequestParam("ability") String ability, Model model,
                       @RequestParam(value = "image", required = false) MultipartFile image) {
        Stand stand = id == null ? null : lookup(id);
        name = name.strip();
        userName = userName.strip();
        ability = ability.strip();
        int part = parsePart(storyPart);
        String error = null;
        if (name.isEmpty() || name.length() > 80) error = "스탠드 이름은 1~80자로 입력해 주세요.";
        else if (userName.isEmpty() || userName.length() > 80) error = "본체 이름은 1~80자로 입력해 주세요.";
        else if (part < 3 || part > 9) error = "등장 부는 3부부터 9부까지 선택해 주세요.";
        else if (ability.isEmpty() || ability.length() > 2000) error = "능력 설명은 1~2000자로 입력해 주세요.";

        if (error != null) {
            if (stand != null) model.addAttribute("imageFilename", stand.getImageFilename());
            return form(model, id, name, userName, part, ability, error);
        }

        if (stand == null) stand = new Stand(name, userName, part, ability);
        else stand.revise(name, userName, part, ability);

        if (image != null && !image.isEmpty()) {
            stand.changeImage(saveImage(image));
        }

        return "redirect:/stands/" + repository.save(stand).getId();
    }

    @GetMapping("/stands/{id}")
    public String detail(@PathVariable("id") Long id, Model model) {
        model.addAttribute("stand", lookup(id));
        return "stands/detail";
    }

    @GetMapping("/stands/{id}/edit")
    public String editForm(@PathVariable("id") Long id, Model model) {
        Stand row = lookup(id);
        model.addAttribute("imageFilename", row.getImageFilename());

        return form(model, id, row.getName(), row.getUserName(), row.getStoryPart(), row.getAbility(), null);
    }

    @PostMapping("/stands/{id}/delete")
    public String delete(@PathVariable("id") Long id) {
        repository.delete(lookup(id));
        return "redirect:/stands";
    }

    private Stand lookup(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "등록된 스탠드를 찾을 수 없습니다."));
    }

    private String form(Model model, Long id, String name, String userName,
                        int storyPart, String ability, String error) {
        model.addAttribute("standId", id);
        model.addAttribute("action", id == null ? "/stands" : "/stands/" + id + "/edit");
        model.addAttribute("name", name);
        model.addAttribute("userName", userName);
        model.addAttribute("storyPart", storyPart);
        model.addAttribute("ability", ability);
        model.addAttribute("error", error);
        return "stands/form";
    }

    private int parsePart(String raw) {
        try { return Integer.parseInt(raw.strip()); }
        catch (NumberFormatException e) { return 0; }
    }

    private String saveImage(MultipartFile image) {
        if (image.getSize() > MAX_IMAGE_SIZE) {
            throw new ResponseStatusException(
                    HttpStatus.PAYLOAD_TOO_LARGE, "이미지는 5MB 이하로 올려 주세요.");
        }

        // 원래 파일 확장자 대신 파일 내용에서 이미지 형식을 확인한다.
        String extension;
        try (InputStream input = image.getInputStream();
             ImageInputStream imageInput = ImageIO.createImageInputStream(input)) {

            if (imageInput == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "이미지 파일을 읽을 수 없습니다.");
            }

            var readers = ImageIO.getImageReaders(imageInput);
            if (!readers.hasNext()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "JPG 또는 PNG 이미지를 올려 주세요.");
            }

            ImageReader reader = readers.next();
            try {
                extension = switch (reader.getFormatName()) {
                    case "JPEG", "jpeg", "JPG", "jpg" -> ".jpg";
                    case "PNG", "png" -> ".png";
                    default -> throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "JPG 또는 PNG 이미지를 올려 주세요.");
                };
            } finally {
                reader.dispose();
            }
        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "이미지 파일을 읽을 수 없습니다.", e);
        }

        String filename = UUID.randomUUID() + extension;
        Path destination = UPLOAD_DIR.resolve(filename);

        try {
            Files.createDirectories(UPLOAD_DIR);
            image.transferTo(destination);
            return filename;
        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR, "이미지를 저장하지 못했습니다.", e);
        }
    }
}
