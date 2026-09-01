package jp.co.sss.shop.controller.client.order;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import jp.co.sss.shop.bean.OrderBean;
import jp.co.sss.shop.bean.OrderProductBean;
import jp.co.sss.shop.bean.UserBean;
import jp.co.sss.shop.entity.Carts;
import jp.co.sss.shop.entity.CartProduct;
import jp.co.sss.shop.entity.Order;
import jp.co.sss.shop.entity.OrderProduct;
import jp.co.sss.shop.entity.User;
import jp.co.sss.shop.form.OrderInputForm;
import jp.co.sss.shop.repository.CartProductRepository;
import jp.co.sss.shop.repository.CartRepository;
import jp.co.sss.shop.repository.OrderItemRepository;
import jp.co.sss.shop.repository.OrderRepository;
import jp.co.sss.shop.repository.UserRepository;
import jp.co.sss.shop.service.BeanTools;
import jp.co.sss.shop.service.PriceCalc;
import jp.co.sss.shop.util.Constant;

/**
 * 注文確定機能(一般会員用)のコントローラクラス
 *
 * @author SystemShared
 */
@Controller
public class ClientOrderController {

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
	 * 注文情報　リポジトリ
	 */
	@Autowired
	OrderRepository orderRepository;

	/**
	 * 注文商品情報　リポジトリ
	 */
	@Autowired
	OrderItemRepository orderItemRepository;

	/**
	 * 会員情報　リポジトリ
	 */
	@Autowired
	UserRepository userRepository;

	/**
	 * セッション
	 */
	@Autowired
	HttpSession session;

	/**
	 * Entity、Form、Bean間のデータ生成、コピーサービス
	 */
	@Autowired
	BeanTools beanTools;

	/**
	 * 合計金額計算サービス
	 */
	@Autowired
	PriceCalc priceCalc;

	/**
	 * 注文情報入力画面　表示処理
	 *
	 * @param model Viewとの値受渡し
	 * @return "client/order/input" 注文情報入力画面　表示
	 */
	@RequestMapping(path = "/client/order/input", method = RequestMethod.GET)
	public String input(Model model) {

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

		// カートの中身を取得。空の場合はカート画面へ差し戻す
		Carts cart = cartRepository.findByUser(user);
		List<CartProduct> cartProductList = cart == null ? null : cartProductRepository.findByCart(cart);
		if (cartProductList == null || cartProductList.isEmpty()) {
			return "redirect:/client/cart/list";
		}

		// 会員情報の氏名、電話番号を入力フォームの初期値にセット
		OrderInputForm orderInputForm = new OrderInputForm();
		orderInputForm.setName(user.getName());
		orderInputForm.setPhoneNumber(user.getPhoneNumber());
		orderInputForm.setPayMethod(Constant.DEFAULT_PAYMENT_METHOD);

		model.addAttribute("orderInputForm", orderInputForm);

		return "client/order/input";
	}

	/**
	 * 注文確定処理
	 *
	 * @param form 入力フォーム
	 * @param result 入力値チェックの結果
	 * @param model Viewとの値受渡し
	 * @return
	 * 	入力値エラーあり："client/order/input" 入力画面　表示
	 * 	入力値エラーなし："redirect:/client/order/complete" 完了画面　表示処理
	 */
	@RequestMapping(path = "/client/order/confirm", method = RequestMethod.POST)
	public String confirm(@Valid @ModelAttribute OrderInputForm form, BindingResult result, Model model) {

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

		if (result.hasErrors()) {
			// 入力値にエラーがあった場合、入力画面を再表示
			return "client/order/input";
		}

		// ログイン中の会員のカートの中身を取得
		Carts cart = cartRepository.findByUser(user);
		List<CartProduct> cartProductList = cart == null ? null : cartProductRepository.findByCart(cart);
		if (cartProductList == null || cartProductList.isEmpty()) {
			// カートが空の場合(二重送信など)、カート画面へ差し戻す
			return "redirect:/client/cart/list";
		}

		// 注文情報を1件作成
		Order order = new Order();
		order.setUser(user);
		order.setName(form.getName());
		order.setPhoneNumber(form.getPhoneNumber());
		order.setPayMethod(form.getPayMethod());
		order = orderRepository.save(order);

		// カート内の商品を、注文商品として1件ずつ登録
		for (CartProduct cartProduct : cartProductList) {
			OrderProduct orderProduct = new OrderProduct();
			orderProduct.setOrder(order);
			orderProduct.setProduct(cartProduct.getProduct());
			orderProduct.setPrice(cartProduct.getProduct().getPrice());
			orderItemRepository.save(orderProduct);
		}

		// カートの中身を空にする
		cartProductRepository.deleteAll(cartProductList);

		// 完了画面　表示処理
		// 二重送信防止のためリダイレクトを行う
		return "redirect:/client/order/complete";
	}

	/**
	 * 注文完了画面　表示処理
	 *
	 * @return "client/order/complete" 注文完了画面　表示
	 */
	@RequestMapping(path = "/client/order/complete", method = RequestMethod.GET)
	public String complete() {

		return "client/order/complete";
	}

	/**
	 * 注文履歴一覧画面　表示処理
	 *
	 * @param model Viewとの値受渡し
	 * @return "client/order/list" 注文履歴一覧画面　表示
	 */
	@RequestMapping(path = "/client/order/list", method = RequestMethod.GET)
	public String list(Model model) {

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

		// ログイン中の会員の注文情報を、新しい順で取得
		List<Order> orderList = orderRepository.findByUserOrderByInsertDateDescIdDesc(user);

		// 注文情報リストを生成
		List<OrderBean> orderBeanList = new ArrayList<>();
		for (Order order : orderList) {
			// BeanToolsクラスのcopyEntityToOrderBeanメソッドを使用して表示する注文情報を生成
			OrderBean orderBean = beanTools.copyEntityToOrderBean(order);
			orderBean.setId(order.getId());
			// 支払い方法をセット(Order.payMethodはInteger、OrderBean.payMethodはStringのため、
			// copyEntityToOrderBean内のBeanUtils.copyPropertiesでは型不一致によりコピーされない)
			orderBean.setPayMethod(String.valueOf(order.getPayMethod()));

			// 合計金額を算出
			int total = priceCalc.orderItemPriceTotal(order.getOrderItemsList());
			orderBean.setTotalPrice(total);

			orderBeanList.add(orderBean);
		}

		// 注文情報リストをViewへ渡す
		model.addAttribute("orders", orderBeanList);

		return "client/order/list";
	}

	/**
	 * 注文履歴詳細画面　表示処理
	 *
	 * @param id 注文ID
	 * @param model Viewとの値受渡し
	 * @return "client/order/detail" 注文履歴詳細画面　表示
	 */
	@RequestMapping(path = "/client/order/detail/{id}", method = RequestMethod.GET)
	public String detail(@PathVariable Integer id, Model model) {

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

		// 対象の注文情報を取得
		Order order = orderRepository.findById(id).orElse(null);
		if (order == null || order.getUser() == null || !order.getUser().getId().equals(user.getId())) {
			// 対象が無い、またはログイン中の会員の注文ではない場合、エラー
			return "redirect:/syserror";
		}

		// 表示する注文情報を生成
		OrderBean orderBean = beanTools.copyEntityToOrderBean(order);
		orderBean.setId(order.getId());
		orderBean.setPayMethod(String.valueOf(order.getPayMethod()));

		// 注文商品情報を取得
		List<OrderProductBean> orderProductBeanList = beanTools.generateOrderProductBeanList(order.getOrderItemsList());

		// 合計金額を算出
		int total = priceCalc.orderItemPriceTotal(order.getOrderItemsList());

		// 注文情報をViewへ渡す
		model.addAttribute("order", orderBean);
		model.addAttribute("orderProducts", orderProductBeanList);
		model.addAttribute("total", total);

		return "client/order/detail";
	}

	/**
	 * 領収書画面　表示処理
	 * 本人確認のロジックは、注文履歴詳細画面(detail)と同一のものを用いる
	 *
	 * @param id 注文ID
	 * @param model Viewとの値受渡し
	 * @return "client/order/receipt" 領収書画面 表示
	 */
	@RequestMapping(path = "/client/order/receipt/{id}", method = RequestMethod.GET)
	public String receipt(@PathVariable Integer id, Model model) {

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

		// 対象の注文情報を取得
		Order order = orderRepository.findById(id).orElse(null);
		if (order == null || order.getUser() == null || !order.getUser().getId().equals(user.getId())) {
			// 対象が無い、またはログイン中の会員の注文ではない場合、エラー
			return "redirect:/syserror";
		}

		// 表示する注文情報を生成
		OrderBean orderBean = beanTools.copyEntityToOrderBean(order);
		orderBean.setId(order.getId());
		orderBean.setPayMethod(String.valueOf(order.getPayMethod()));

		// 注文商品情報を取得
		List<OrderProductBean> orderProductBeanList = beanTools.generateOrderProductBeanList(order.getOrderItemsList());

		// 合計金額を算出
		int total = priceCalc.orderItemPriceTotal(order.getOrderItemsList());

		// 発行日(現在日時)を生成
		String issueDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy年MM月dd日"));

		// 領収書情報をViewへ渡す
		model.addAttribute("order", orderBean);
		model.addAttribute("orderProducts", orderProductBeanList);
		model.addAttribute("total", total);
		model.addAttribute("issueDate", issueDate);
		// 宛名は、会員本人の氏名(注文時の送付先氏名とは別物)を使用する
		model.addAttribute("recipientName", user.getName());

		return "client/order/receipt";
	}

}
