package com.ejemplo.app.controllers;

import com.ejemplo.app.models.Categoria;
import com.ejemplo.app.services.CategoriaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

class CategoryControllerTest {

    @Mock
    private CategoriaService categoriaService;

    @InjectMocks
    private CategoriaController sut;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void whenSayHello_shouldReturnStringHello() {
        String result = sut.sayHello();
        assertEquals("Hello", result);
    }

    @Test
    void whenGetAllCategories_shoulReturnListOfCategories() {
        ArrayList<Categoria> expected = this.getListOfCategories();
        when(categoriaService.listarTodas()).thenReturn(expected);

        ArrayList<Categoria> result = (ArrayList<Categoria>) sut.getAllCategories();
        assertEquals(result, expected);
    }

    private ArrayList<Categoria> getListOfCategories() {
        ArrayList<Categoria> categories = new ArrayList<>();

        Categoria category = new Categoria(1L, "Category 1", "Description 1");
        categories.add(category);

        category = new Categoria(2L, "Category 2", "Description 2");
        categories.add(category);

        category = new Categoria(3L, "Category 3", "Description 3");
        categories.add(category);

        return categories;
    }
}