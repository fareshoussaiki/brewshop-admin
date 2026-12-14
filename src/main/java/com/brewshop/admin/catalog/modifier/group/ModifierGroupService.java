package com.brewshop.admin.catalog.modifier.group;

import java.util.List;

public interface ModifierGroupService {

    List<ModifierGroup> getAllGroups();

    ModifierGroup createGroup(ModifierGroupCreationDTO dto);
}
