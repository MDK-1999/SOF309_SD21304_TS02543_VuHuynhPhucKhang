package com.poly.sof309.ui.tests;

import java.math.BigDecimal;
import com.poly.sof309.ui.pages.ProductPage;
import com.poly.sof309.ui.pages.ProductPage.ProductRow;
import com.poly.sof309.ui.pages.StorefrontPage;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class CrudTest extends UiTestSupport {
    private static final String SSD_CATEGORY = "5"; // ID danh mục SSD trong dữ liệu H2 demo
    private static final int INITIAL_STOCK = 4;

    private ProductRow created;
    private ProductRow updated;

    @Test(groups = "smoke", description = "Thêm sản phẩm và kiểm tra trang chi tiết")
    public void createProduct() {
        ProductPage products = openProductsAsStaff();
        String name = "SSD QA " + runId();
        products.add(name, SSD_CATEGORY, 1250000, INITIAL_STOCK);

        assertTrue(products.successMessage().contains("Cập nhật thành công"));
        created = products.findRow(name);
        assertProduct(created, 1250000, true);

        StorefrontPage store = new StorefrontPage(driver, baseUrl);
        store.openProduct(created.id());
        assertEquals(store.productTitle(), name);
    }

    @Test(groups = "regression", dependsOnMethods = "createProduct",
            description = "Hủy sửa, sau đó lưu thay đổi và giữ nguyên tồn kho")
    public void updateProduct() {
        ProductPage products = openProductsAsStaff();
        products.cancelEdit(created.id(), created.name() + " chưa lưu");
        products.open();
        assertEquals(products.findRow(created.name()).id(), created.id());

        String updatedName = created.name() + " v2";
        products.edit(created.id(), updatedName, 1230000);
        assertTrue(products.successMessage().contains("Cập nhật thành công"));
        updated = products.findRow(updatedName);
        assertEquals(updated.id(), created.id());
        assertProduct(updated, 1230000, true);

        StorefrontPage store = new StorefrontPage(driver, baseUrl);
        store.openProduct(updated.id());
        assertEquals(store.productTitle(), updatedName);
    }

    @Test(groups = "regression", dependsOnMethods = "updateProduct",
            description = "Ngừng bán sản phẩm và xác nhận trang chi tiết trả 404")
    public void stopSellingProduct() {
        ProductPage products = openProductsAsStaff();
        products.stopSelling(updated.id());
        assertTrue(products.successMessage().contains("Cập nhật thành công"));
        assertFalse(products.findRow(updated.name()).active());

        StorefrontPage store = new StorefrontPage(driver, baseUrl);
        store.openProduct(updated.id());
        assertEquals(store.notFoundCode(), "404");
    }

    private ProductPage openProductsAsStaff() {
        loginAsStaff();

        ProductPage products = new ProductPage(driver, baseUrl);
        products.open();
        return products;
    }

    private void assertProduct(ProductRow product, int price, boolean active) {
        assertEquals(new BigDecimal(product.price()).compareTo(BigDecimal.valueOf(price)), 0,
                "Giá sản phẩm đã lưu");
        assertEquals(product.stock(), INITIAL_STOCK, "Tồn kho");
        assertEquals(product.active(), active, "Trạng thái đang bán");
    }
}
