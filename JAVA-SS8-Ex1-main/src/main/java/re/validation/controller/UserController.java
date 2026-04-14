package re.validation.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import re.validation.dto.AddressDto;
@Controller

public class UserController {
    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("address", new AddressDto());
        return "form";
    }
    @PostMapping("/update")
    public String updateAddress(@Valid @ModelAttribute("address") AddressDto address, BindingResult bindingResult, Model model) {

         if(bindingResult.hasErrors()) {

             return "form";
         }
         return "success";
    }
}
// Phần 1 – Vì sao code cũ bị lỗi?

// (1) Lọt toàn dấu cách vào DB
// - Ở DTO dùng kiểu ràng buộc kiểu @NotNull / @NotEmpty:
//   + @NotNull chỉ cấm null → "   " vẫn OK
//   + @NotEmpty chỉ cấm "" → "   " vẫn được tính là không rỗng
// - Không dùng @NotBlank (tự trim rồi mới check) nên chuỗi toàn space vẫn qua được
// → DB nhận địa chỉ / tên nhận hàng trắng tinh

// (2) Gửi từ Postman → không bị chặn, dễ văng 500
// - Nếu Controller nhận request kiểu:
//     public ResponseEntity<String> updateAddress(@RequestBody AddressDto dto)
//   mà KHÔNG có @Valid:
//   + Cơ chế Bean Validation JSR 380 KHÔNG chạy
//   + Dữ liệu null, "", "   "... cứ thế chảy xuống tầng dưới (service / repository)
//   + Gây NullPointerException, lỗi nghiệp vụ... → 500 Internal Server Error
//
// - Ngay cả khi có validation mà không cấu hình xử lý lỗi chuẩn:
//   + Spring ném MethodArgumentNotValidException
//   + Không bắt / không map sang response đẹp → client vẫn chỉ thấy 500
//
// Tóm lại:
// - Annotation không đúng loại → không chặn được chuỗi toàn khoảng trắng
// - Thiếu @Valid (và cơ chế xử lý lỗi) ở Controller → request bẩn từ Postman làm văng 500
