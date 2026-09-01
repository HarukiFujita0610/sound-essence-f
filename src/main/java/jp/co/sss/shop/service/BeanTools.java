package jp.co.sss.shop.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jp.co.sss.shop.bean.CategoryBean;
import jp.co.sss.shop.bean.ProductBean;
import jp.co.sss.shop.bean.OrderBean;
import jp.co.sss.shop.bean.OrderProductBean;
import jp.co.sss.shop.bean.CartBean;
import jp.co.sss.shop.bean.CartProductBean;
import jp.co.sss.shop.bean.FavoriteBean;
import jp.co.sss.shop.entity.Category;
import jp.co.sss.shop.entity.Product;
import jp.co.sss.shop.entity.ProductCategory;
import jp.co.sss.shop.entity.Order;
import jp.co.sss.shop.entity.OrderProduct;
import jp.co.sss.shop.entity.CartProduct;
import jp.co.sss.shop.entity.Favorite;
import jp.co.sss.shop.form.ProductForm;
import jp.co.sss.shop.repository.ProductCategoryRepository;


/**
 * オブジェクト間でのフィールドコピー処理を行うクラス
 *
 * @author System Shared
 */
@Service
public class BeanTools {

	@Autowired
	ProductCategoryRepository productCategoryRepository;
	
	/**
	 * ItemFormクラスの各フィールドの値をItemBeanクラスにコピー
	 *
	 * @param form コピー元のオブジェクト
	 * @return コピー先のオブジェクト
	 */
	public ProductBean copyItemFormToItemBean(ProductForm form) {

		ProductBean bean = new ProductBean();

		// 商品フォームに入力された情報を商品情報にコピー
		BeanUtils.copyProperties(form, bean);

		bean.setId(form.getId());

		//		bean.setPrice(Integer.parseInt(form.getPrice()));

		bean.setCategoryIds(form.getCategoryIds());

		//		bean.setStock(Integer.parseInt(form.getStock()));

		return bean;
	}

	/**
	 * ProductFormクラスの各フィールドの値をProductエンティティにコピー
	 *
	 * @param form コピー元のオブジェクト
	 * @return コピー先のエンティティ
	 */
	public Product copyItemFormToEntity(ProductForm form) {
		Product entity = new Product();

		BeanUtils.copyProperties(form, entity);

		if (form.getId() != null) {
			entity.setId(form.getId());
		}

		return entity;
	}

	/**
	 * Productエンティティの各フィールドの値をBeanクラスにコピー
	 *
	 * @param entity  コピー元のエンティティ
	 * @return コピー先のオブジェクト
	 */
	public ProductBean copyEntityToProductBean(Product entity) {
    ProductBean bean = new ProductBean();

    BeanUtils.copyProperties(entity, bean);

    // 中間テーブルから、このProductに紐づくカテゴリ情報を取得
    List<ProductCategory> productCategories = productCategoryRepository.findByProduct(entity);

    List<Integer> categoryIds = new ArrayList<>();
    List<String> categoryNames = new ArrayList<>();
    for (ProductCategory pc : productCategories) {
        categoryIds.add(pc.getCategory().getId());
        categoryNames.add(pc.getCategory().getName());
    }

    bean.setCategoryIds(categoryIds);
    bean.setCategoryNames(categoryNames);

    return bean;
}

	/**
	 * Orderエンティティの各フィールドの値をOrderBeanクラスにコピー
	 *
	 * @param entity  コピー元のエンティティ
	 * @return コピー先のオブジェクト
	 */
	public OrderBean copyEntityToOrderBean(Order entity) {
		OrderBean bean = new OrderBean();

		BeanUtils.copyProperties(entity, bean);

		bean.setInsertDate(entity.getInsertDate());

		return bean;
	}

	//ここから

	/**
	 * Productエンティティの各フィールドの値をProductFormクラスにコピー
	 *
	 * @param entity コピー元のエンティティ         
	 * @return Form コピー先のオブジェクト
	 */
	public ProductForm copyEntityToProductForm(Product entity) {
		ProductForm form = new ProductForm();

		BeanUtils.copyProperties(entity, form);

		//中間テーブルから、カテゴリ情報を取得
		List<ProductCategory> productCategories = productCategoryRepository.findByProduct(entity);
		
    List<Integer> categoryIds = new ArrayList<>();
    List<String> categoryNames = new ArrayList<>();
	for (ProductCategory pc : productCategories) {
        categoryIds.add(pc.getCategory().getId());
        categoryNames.add(pc.getCategory().getName());
    }

	form.setCategoryIds(categoryIds);
	form.setCategoryNames(categoryNames);

	return form;
	}

	/**
	 * Productエンティティの各フィールドの値をProductBeanクラスにコピー(リスト形式)
	 *
	 * @param entityList コピー元のエンティティ(リスト形式)
	 * @return コピー先のオブジェクト(リスト形式)
	 */
public List<ProductBean> copyEntityListToProductBeanList(List<Product> entityList) {
    
    List<ProductBean> beanList = new ArrayList<>();

    for (Product entity : entityList) {
        ProductBean bean = new ProductBean();
        BeanUtils.copyProperties(entity, bean);

        List<ProductCategory> productCategories = productCategoryRepository.findByProduct(entity);
        
        List<String> categoryNames = new ArrayList<>(); //商品ごとに新しく作る
        List<Integer> categoryIds = new ArrayList<>();
        
        for (ProductCategory pc : productCategories) {
            categoryNames.add(pc.getCategory().getName());//pc.getCategory() を挟む
            categoryIds.add(pc.getCategory().getId());
        }

        bean.setCategoryNames(categoryNames);
        bean.setCategoryIds(categoryIds);

        beanList.add(bean); // ← beanをリストに追加するのも忘れずに
    }

    return beanList;
}

	/**
	 * Categoryエンティティの各フィールドの値をCategoryBeanクラスにコピー(リスト形式)
	 *
	 * @param entityList コピー元のエンティティ(リスト形式)
	 * @return コピー先のオブジェクト(リスト形式)
	 */
	public List<CategoryBean> copyEntityListToCategoryBeanList(List<Category> entityList) {
		List<CategoryBean> beanList = new ArrayList<CategoryBean>();

		for (Category entity : entityList) {
			CategoryBean bean = new CategoryBean();
			BeanUtils.copyProperties(entity, bean);
			beanList.add(bean);
		}

		return beanList;
	}

/**
 * 商品情報から、注文商品情報を生成する
 * @param product 商品情報
 * @return 注文商品情報
 */
public OrderProductBean generateOrderProductBean(Product product) {
    OrderProductBean orderProductBean = new OrderProductBean();
    BeanUtils.copyProperties(product, orderProductBean);

    return orderProductBean;
}
	
	/**
	 * OrderItemエンティティのリストから、OrderItemBeanのリストを生成
	 * 
	 * @param orderItemList エンティティのリスト
	 * @return OrderItemBeanのリスト 小計も含む注文商品情報リスト
	 */
public List<OrderProductBean> generateOrderProductBeanList(List<OrderProduct> orderProductList) {

    List<OrderProductBean> orderProductBeanList = new ArrayList<OrderProductBean>();
    for (OrderProduct orderProduct : orderProductList) {
        OrderProductBean orderProductBean = new OrderProductBean();

        ProductBean productBean = new ProductBean();
        productBean.setName(orderProduct.getProduct().getName()); // ← product経由でOK
        orderProductBean.setProduct(productBean);

        //購入時単価をセット
        orderProductBean.setPrice(orderProduct.getPrice()); // ← OrderProduct自体が持ってるprice

        orderProductBeanList.add(orderProductBean);
    }
    return orderProductBeanList;
}

	/**
	 * CartProductエンティティのリストから、CartBeanを生成する
	 *
	 * @param cartProductList カート商品エンティティのリスト
	 * @return カート情報Bean
	 */
	public CartBean generateCartBean(List<CartProduct> cartProductList) {

		List<CartProductBean> cartProductBeanList = new ArrayList<>();
		for (CartProduct cartProduct : cartProductList) {
			CartProductBean cartProductBean = new CartProductBean();

			// カート商品に紐づく商品情報を、ProductBeanに変換してセット
			ProductBean productBean = copyEntityToProductBean(cartProduct.getProduct());
			cartProductBean.setProduct(productBean);

			cartProductBeanList.add(cartProductBean);
		}

		CartBean cartBean = new CartBean();
		cartBean.setProducts(cartProductBeanList);

		return cartBean;
	}

	/**
	 * Favoriteエンティティのリストから、FavoriteBeanのリストを生成する
	 *
	 * @param favoriteList お気に入りエンティティのリスト
	 * @return お気に入り情報Beanのリスト
	 */
	public List<FavoriteBean> generateFavoriteBeanList(List<Favorite> favoriteList) {

		List<FavoriteBean> favoriteBeanList = new ArrayList<>();
		for (Favorite favorite : favoriteList) {
			FavoriteBean favoriteBean = new FavoriteBean();

			// お気に入りに紐づく商品情報を、ProductBeanに変換してセット
			ProductBean productBean = copyEntityToProductBean(favorite.getProduct());
			favoriteBean.setProduct(productBean);

			favoriteBeanList.add(favoriteBean);
		}

		return favoriteBeanList;
	}
}
