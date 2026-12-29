package com.pothsobuj;
import java.security.Principal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.ResponseEntity;

@Controller
public class ProfileController {
    private final UserRepo users; private final PasswordEncoder encoder;
    public ProfileController(UserRepo u, PasswordEncoder e) { users = u; encoder = e; }
    private AppUser me(Principal p) { return users.findByUsername(p.getName()).orElseThrow(); }

    @GetMapping("/profile") String profile(Principal p, Model m) { m.addAttribute("me", me(p)); return "profile"; }

    @PostMapping("/profile") String save(@RequestParam String fullName, @RequestParam String phone,
                                         @RequestParam String emergencyPhone, Principal p) {
        var u = me(p);
        u.fullName = fullName.trim(); u.phone = phone.trim(); u.emergencyPhone = emergencyPhone.trim();
        users.save(u);
        return "redirect:/profile?saved";
    }

    @PostMapping("/profile/photo") String upload(@RequestParam MultipartFile photo, Principal p) throws java.io.IOException {
        String type = photo.getContentType();
        if (photo.isEmpty() || photo.getSize() > 1_000_000 || !("image/jpeg".equals(type) || "image/png".equals(type)))
            return "redirect:/profile?badphoto";
        var u = me(p);
        u.photo = photo.getBytes(); u.photoType = type;
        users.save(u);
        return "redirect:/profile?saved";
    }

    @GetMapping("/profile/photo") ResponseEntity<byte[]> photo(Principal p) {
        var u = me(p);
        if (u.photo == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok().header("Content-Type", u.photoType).header("Cache-Control", "no-store").body(u.photo);
    }

    @PostMapping("/profile/password") String password(@RequestParam String current, @RequestParam String next, Principal p) {
        var u = me(p);
        if (next.length() < 6 || !encoder.matches(current, u.password)) return "redirect:/profile?wrong";
        u.password = encoder.encode(next); users.save(u);
        return "redirect:/profile?changed";
    }

    @PostMapping("/profile/limit") String limit(@RequestParam double limit, Principal p) {
        var u = me(p);
        if (limit > 0) { u.co2Limit = limit; users.save(u); }
        return "redirect:/dashboard";
    }
}