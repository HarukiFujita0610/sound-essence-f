package jp.co.sss.shop.controller.admin.order;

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
import org.springframework.web.bind.annotation.RequestParam;

import jp.co.sss.shop.bean.OrderBean;
import jp.co.sss.shop.bean.OrderProductBean;
import jp.co.sss.shop.entity.Order;
import jp.co.sss.shop.form.OrderUpdateForm;
import jp.co.sss.shop.repository.OrderRepository;
import jp.co.sss.shop.service.BeanTools;
import jp.co.sss.shop.service.PriceCalc;

/**
 * 注文管理 氏名・電話番号 変更機能(運用管理者、システム管理者用)のコントローラクラス
 *
 * 商品・金額・注文日など、注文そのものの記録は変更対象としない。
 *
 * @author SystemShared
 *
 * TIPS: 会員情報変更機能に類似したPRG(セッション経由の入力→確認→完了)処理です。
 */
@Controller
public class AdminOrderUpdateController {

	/**
	 * 注文情報　リポジトリ
	 */
	@Autowired
	OrderRepository orderRepository;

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
	 * 編集画面で参照表示する注文情報(商品・金額・注文日など、変更不可の項目)をModelへ設定する
	 *
	 * @param model Viewとの値受渡し
	 * @param orderId 表示対象の注文ID
	 * @return true:設定成功、false:対象の注文情報が無い
	 */
	private boolean addOrderReferenceAttributes(Model model, Integer orderId) {

		Order order = orderRepository.findById(orderId).orElse(null);
		if (order == null) {
			return false;
		}

		OrderBean orderBean = beanTools.copyEntityToOrderBean(order);
		// 支払い方法をセット(Order.payMethodはInteger、OrderBean.payMethodはStringのため、
		// copyEntityToOrderBean内のBeanUtils.copyPropertiesでは型不一致によりコピーされない)
		orderBean.setPayMethod(String.valueOf(order.getPayMethod()));

		List<OrderProductBean> orderItemBeanList = beanTools.generateOrderProductBeanList(order.getOrderItemsList());
		int total = priceCalc.orderItemPriceTotal(order.getOrderItemsList());

		model.addAttribute("order", orderBean);
		model.addAttribute("orderItemBeans", orderItemBeanList);
		model.addAttribute("total", total);

		return true;
	}

	/**
	 * 入力画面　初期表示処理(POST)
	 *
	 * @param id 変更対象の注文ID
	 * @return "redirect:/admin/order/update/input" 変更入力画面　表示処理
	 */
	@RequestMapping(path = "/admin/order/update/input/{id}", method = RequestMethod.POST)
	public String updateInputInit(@PathVariable Integer id) {

		// 変更対象の注文情報を取得
		Order order = orderRepository.findById(id).orElse(null);
		if (order == null) {
			// 対象が無い場合、エラー
			return "redirect:/syserror";
		}

		// 初期表示用フォーム情報の生成(氏名・電話番号のみ)
		OrderUpdateForm orderForm = new OrderUpdateForm();
		orderForm.setId(order.getId());
		orderForm.setName(order.getName());
		orderForm.setPhoneNumber(order.getPhoneNumber());

		// 変更入力フォームをセッションに保持
		session.setAttribute("orderForm", orderForm);

		// 変更入力画面　表示処理
		return "redirect:/admin/order/update/input";

	}

	/**
	 * 入力画面　表示処理
	 *
	 * @param model Viewとの値受渡し
	 * @return "admin/order/update_input" 変更入力画面 表示
	 */
	@RequestMapping(path = "/admin/order/update/input", method = RequestMethod.GET)
	public String updateInput(Model model) {

		// セッションから入力フォーム取得
		OrderUpdateForm orderForm = (OrderUpdateForm) session.getAttribute("orderForm");
		if (orderForm == null) {
			// セッション情報がない場合、エラー
			return "redirect:/syserror";
		}
		model.addAttribute("orderForm", orderForm);

		// 参照表示用の注文情報(商品・金額・注文日など)を設定
		if (!addOrderReferenceAttributes(model, orderForm.getId())) {
			return "redirect:/syserror";
		}

		BindingResult result = (BindingResult) session.getAttribute("result");
		if (result != null) {
			// セッションにエラー情報がある場合、エラー情報を画面表示設定
			model.addAttribute("org.springframework.validation.BindingResult.orderForm", result);
			session.removeAttribute("result");
		}

		// 変更入力画面　表示
		return "admin/order/update_input";

	}

	/**
	 * 変更確認処理
	 *
	 * @param form 入力フォーム
	 * @param result 入力チェック結果
	 * @return
	 *   入力値エラーあり："redirect:/admin/order/update/input" 変更入力画面へ
	 *   入力値エラーなし："redirect:/admin/order/update/check" 変更確認画面へ
	 */
	@RequestMapping(path = "/admin/order/update/check", method = RequestMethod.POST)
	public String updateInputCheck(@Valid @ModelAttribute("orderForm") OrderUpdateForm form, BindingResult result) {

		// 直前のセッション情報を取得
		OrderUpdateForm lastOrderForm = (OrderUpdateForm) session.getAttribute("orderForm");
		if (lastOrderForm == null) {
			// セッション情報が無い場合、エラー
			return "redirect:/syserror";
		}

		// 入力フォーム情報をセッションに保持
		session.setAttribute("orderForm", form);

		if (result.hasErrors()) {
			// 入力値にエラーがあった場合、入力画面に戻る
			session.setAttribute("result", result);

			return "redirect:/admin/order/update/input";
		}

		// 変更確認画面　表示処理
		return "redirect:/admin/order/update/check";
	}

	/**
	 * 確認画面　表示処理
	 *
	 * @param model Viewとの値受渡し
	 * @return "admin/order/update_check" 確認画面表示
	 */
	@RequestMapping(path = "/admin/order/update/check", method = RequestMethod.GET)
	public String updateCheck(Model model) {

		// セッションから入力フォーム情報取得
		OrderUpdateForm orderForm = (OrderUpdateForm) session.getAttribute("orderForm");
		if (orderForm == null) {
			// セッション情報がない場合、エラー
			return "redirect:/syserror";
		}
		model.addAttribute("orderForm", orderForm);

		// 参照表示用の注文情報(商品・金額・注文日など)を設定
		if (!addOrderReferenceAttributes(model, orderForm.getId())) {
			return "redirect:/syserror";
		}

		// 変更確認画面　表示
		return "admin/order/update_check";

	}

	/**
	 * 変更登録、完了画面表示処理
	 *
	 * @return "redirect:/admin/order/update/complete" 変更完了画面　表示へ
	 */
	@RequestMapping(path = "/admin/order/update/complete", method = RequestMethod.POST)
	public String updateComplete() {

		// セッション保持情報から入力値再取得
		OrderUpdateForm orderForm = (OrderUpdateForm) session.getAttribute("orderForm");
		if (orderForm == null) {
			// セッション情報がない場合、エラー
			return "redirect:/syserror";
		}

		// 変更対象の注文情報を取得
		Order order = orderRepository.findById(orderForm.getId()).orElse(null);
		if (order == null) {
			// 対象が無い場合、エラー
			return "redirect:/syserror";
		}

		// 氏名・電話番号のみ変更(商品・金額・注文日など他の項目は対象外)
		order.setName(orderForm.getName());
		order.setPhoneNumber(orderForm.getPhoneNumber());

		// 情報を保存
		orderRepository.save(order);

		// セッション情報の削除
		session.removeAttribute("orderForm");

		// 変更完了画面　表示処理
		//二重送信防止のためリダイレクトを行う(詳細画面へのリンク生成用にIDをクエリで渡す)
		return "redirect:/admin/order/update/complete?id=" + order.getId();
	}

	/**
	 * 変更完了画面　表示
	 *
	 * @param id 変更対象だった注文ID(詳細画面へのリンク生成用)
	 * @param model Viewとの値受渡し
	 * @return "admin/order/update_complete"
	 */
	@RequestMapping(path = "/admin/order/update/complete", method = RequestMethod.GET)
	public String updateCompleteFinish(@RequestParam Integer id, Model model) {

		model.addAttribute("id", id);

		return "admin/order/update_complete";
	}

}
