package com.dolphin.platform.dto;

import java.util.List;

import com.dolphin.platform.model.Attachment;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CategoryDto {
	private String id;
    private String name;
    private Attachment image;
    private List<SubcategoryDto> subcategories;
}
