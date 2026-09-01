package jp.co.sss.shop.controller.client.cart;

import java.util.Collections;
import java.util.List;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jp.co.sss.shop.bean.CartBean;
import jp.co.sss.shop.bean.UserBean;
import jp.co.sss.shop.entity.Carts;
import jp.co.sss.shop.entity.CartProduct;
import jp.co.sss.shop.entity.Product;
import jp.co.sss.shop.entity.User;
import jp.co.sss.shop.repository.CartProductRepository;
import jp.co.sss.shop.repository.CartRepository;
import jp.co.sss.shop.repository.OrderItemRepository;
import jp.co.sss.shop.repository.ProductRepository;
import jp.co.sss.shop.repository.UserRepository;
import jp.co.sss.shop.service.BeanTools;
import jp.co.sss.shop.util.Constant;

/**
 * カート機能(一般会員用)のコントローラクラス
 *
 * @author SystemShared
 */
@Controller
public class ClientCartController {

	/**
	 * カート情報　リポジトリ
	 */
	@Autowired
	CartRepository cartRepository;

	/**
	 * カート商品情報　リポジトリ
	 */
	@Autowired
	CartProductRepository cartProductRepository;

	/**
	 * 商品情報　リポジトリ
	 */
	@Autowired
	ProductRepository productRepository;

	/**
	 * 会員情報　リポジトリ
	 */
	@Autowired
	UserRepository userRepository;

	/**
	 * 注文商品情報　リポジトリ(購入済み判定に利用)
	 */
	@Autowired
	OrderItemRepository orderItemRepository;

	/**
	 * セッション
	 */
	@Autowired
	HttpSession session;

	/**
	 * Entity、Form、Bean間のデータコピーサービス
	 */
	@Autowired
	BeanTools beanTools;

	/**
	 * ログイン中の会員のカートに、指定した商品を追加する処理
	 *
	 * @param id 商品ID
	 * @param redirectAttributes リダイレクト先へのメッセージ引き渡し
	 * @return "redirect:/" トップ画面(商品一覧)表示処理
	 */
	@RequestMapping(path = "/client/cart/add", method = RequestMethod.POST)
	public String addCart(@RequestParam Integer id, RedirectAttributes redirectAttributes) {

		// セッションからログイン中の会員情報を取得
		UserBean userBean = (UserBean) session.getAttribute("user");
		if (userBean == null) {
			// ログインしていない場合、エラー
			return "redirect:/syserror";
		}
		User user = userRepository.findByIdAndDeleteFlag(userBean.getId(), Constant.NOT_DELETED);
		if (user == null) {
			return "redirect:/syserror";
		}

		// 追加対象の商品情報を取得
		Product product = productRepository.findByIdAndDeleteFlag(id, Constant.NOT_DELETED);
		if (product == null) {
			// 対象が無い場合、エラー
			return "redirect:/syserror";
		}

		// 購入済みの商品は、カートに追加できない
		if (orderItemRepository.existsByOrder_UserAndProduct(user, product)) {
			redirectAttributes.addFlashAttribute("cartMessageKey", "msg.cart.already.purchased");
			return "redirect:/client/item/detail/" + id;
		}

		// ログイン中の会員のカートを取得。無ければ新規作成
		Carts cart = cartRepository.findByUser(user);
		if (cart == null) {
			cart = new Carts();
			cart.setUser(user);
			cart = cartRepository.save(cart);
		}

		// 既にカートに入っている商品は、重複して追加できない
		if (!cartProductRepository.findByCartAndProduct(cart, product).isEmpty()) {
			redirectAttributes.addFlashAttribute("cartMessageKey", "msg.cart.already.exists");
			return "redirect:/client/item/detail/" + id;
		}

		// カートに商品を追加
		CartProduct cartProduct = new CartProduct();
		cartProduct.setCart(cart);
		cartProduct.setProduct(product);
		cartProductRepository.save(cartProduct);

		return "redirect:/";
	}

	/**
	 * ログイン中の会員のカートから、指定した商品を削除する処理
	 * (未登録の商品IDが指定された場合も含め、何度呼び出してもエラーにならない)
	 *
	 * @param id 商品ID
	 * @return "redirect:/client/cart/list" カート画面 表示処理
	 */
	@RequestMapping(path = "/client/cart/remove", method = RequestMethod.POST)
	public String removeCart(@RequestParam Integer id) {

		// セッションからログイン中の会員情報を取得
		UserBean userBean = (UserBean) session.getAttribute("user");
		if (userBean == null) {
			// ログインしていない場合、エラー
			return "redirect:/syserror";
		}
		User user = userRepository.findByIdAndDeleteFlag(userBean.getId(), Constant.NOT_DELETED);
		if (user == null) {
			return "redirect:/syserror";
		}

		// 削除対象の商品情報を取得
		Product product = productRepository.findByIdAndDeleteFlag(id, Constant.NOT_DELETED);
		if (product == null) {
			return "redirect:/syserror";
		}

		// ログイン中の会員のカートを取得(未作成の場合は何もしない)
		Carts cart = cartRepository.findByUser(user);
		if (cart != null) {
			// カート内に該当商品があれば削除する(無ければ何もしない)
			List<CartProduct> cartProductList = cartProductRepository.findByCartAndProduct(cart, product);
			cartProductRepository.deleteAll(cartProductList);
		}

		return "redirect:/client/cart/list";
	}

	/**
	 * ログイン中の会員のカートの中身を一覧表示する処理
	 *
	 * @param model Viewとの値受渡し
	 * @return "client/cart/list" カート画面 表示
	 */
	@RequestMapping(path = "/client/cart/list", method = RequestMethod.GET)
	public String showCart(Model model) {

		// セッションからログイン中の会員情報を取得
		UserBean userBean = (UserBean) session.getAttribute("user");
		if (userBean == null) {
			// ログインしていない場合、エラー
			return "redirect:/syserror";
		}
		User user = userRepository.findByIdAndDeleteFlag(userBean.getId(), Constant.NOT_DELETED);
		if (user == null) {
			return "redirect:/syserror";
		}

		// ログイン中の会員のカートを取得
		Carts cart = cartRepository.findByUser(user);

		// カート未作成(商品未追加)の場合は、空のリストとして扱う
		List<CartProduct> cartProductList = cart == null ? Collections.emptyList()
				: cartProductRepository.findByCart(cart);

		// カート商品エンティティのリストから、CartBeanを生成
		CartBean cartBean = beanTools.generateCartBean(cartProductList);

		// Viewに渡す
		model.addAttribute("cart", cartBean);

		return "client/cart/list";
	}
}
