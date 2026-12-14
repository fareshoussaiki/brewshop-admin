package com.brewshop.admin.catalog.modifier.group;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/modifiers")
@RequiredArgsConstructor
public class ModifierGroupController {

    private final ModifierGroupService modifierGroupService;

   // @PreAuthorize("hasRole('ADMIN') or hasAuthority('SCOPE_ADMIN')")
    @GetMapping
    public String viewModifierGroups(Model model) {
        model.addAttribute("activeMenu", "modifiers");
        // Initialize DTO with one empty modifier row so the UI has something to render
        ModifierGroupCreationDTO dto = new ModifierGroupCreationDTO();
        dto.getModifiers().add(new ModifierGroupCreationDTO.ModifierItemDTO());

        model.addAttribute("groupForm", dto);
        model.addAttribute("groups", modifierGroupService.getAllGroups());

        return "modifier/index";
    }

   // @PreAuthorize("hasRole('ADMIN') or hasAuthority('SCOPE_ADMIN')")
    @PostMapping
    public String createGroup(@Valid @ModelAttribute("groupForm") ModifierGroupCreationDTO dto,
                              BindingResult bindingResult,
                              Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("groups", modifierGroupService.getAllGroups());
            return "modifier/index";
        }

        modifierGroupService.createGroup(dto);
        return "redirect:/admin/modifiers";
    }
}