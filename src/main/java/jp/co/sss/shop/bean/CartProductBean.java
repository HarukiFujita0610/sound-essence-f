
package jp.co.sss.shop.bean;

// カート商品Bean
public class CartProductBean {

    private ProductBean product;

    //getter
    public ProductBean getProduct() {
        return product;
    }
    
    //setter
    public void setProduct(ProductBean product) {
         this.product = product;    
    }
}
