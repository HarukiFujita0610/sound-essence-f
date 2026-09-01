package jp.co.sss.shop.controller.admin.product;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import jp.co.sss.shop.entity.Product;
import jp.co.sss.shop.form.ProductForm;
import jp.co.sss.shop.repository.ProductRepository;
import jp.co.sss.shop.service.BeanTools;
import jp.co.sss.shop.util.Constant;

/**
 * 商品管理 復活機能(論理削除された商品を元に戻す)のコントローラクラス
 *
 * @author SystemShared
 */
@Controller
public class AdminProductRestoreController {

	/**
	 * 商品情報　リポジトリ
	 */
	@Autowired
	ProductRepository itemRepository;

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
	 * 確認画面　表示処理
	 *
	 * @param id 復活対象ID
	 * @return "admin/item/restore_check" 復活確認画面　表示
	 */
	@RequestMapping(path = "/admin/item/restore/check/{id}", method = RequestMethod.POST)
	public String restoreCheck(@PathVariable Integer id) {

		// 対象の商品情報を取得(削除済みの商品のみ対象)
		Product item = itemRepository.findByIdAndDeleteFlag(id, Constant.DELETED);

		if (item == null) {
			// 対象が無い場合、エラー
			return "redirect:/syserror";
		}

		// 取得情報から表示フォーム情報を生成
		ProductForm itemForm = beanTools.copyEntityToProductForm(item);

		// セッションに取得情報を保持
		session.setAttribute("itemForm", itemForm);

		// 復活確認画面　表示処理
		return "redirect:/admin/item/restore/check";

	}

	/**
	 * 復活確認画面　表示処理(GET)
	 *
	 * @param model Viewとの値受渡し
	 * @return "admin/item/restore_check" 復活確認画面 表示
	 */
	@RequestMapping(path = "/admin/item/restore/check", method = RequestMethod.GET)
	public String restoreCheckView(Model model) {

		//セッションから入力フォーム表示情報取得
		ProductForm itemForm = (ProductForm) session.getAttribute("itemForm");
		if (itemForm == null) {
			// セッション情報がない場合、エラー
			return "redirect:/syserror";
		}

		model.addAttribute("itemForm", itemForm);

		// 復活確認画面　表示
		return "admin/item/restore_check";

	}

	/**
	 * 復活処理、完了画面表示処理
	 *
	 * @return "redirect:/admin/item/restore/complete" 復活完了画面　表示
	 */
	@RequestMapping(path = "/admin/item/restore/complete", method = RequestMethod.POST)
	public String restoreComplete() {

		// セッションから復活対象フォーム情報を取得
		ProductForm itemForm = (ProductForm) session.getAttribute("itemForm");

		if (itemForm == null) {
			// セッション情報がない場合、エラー
			return "redirect:/syserror";

		}

		// 商品情報を取得(削除済みの商品のみ対象)
		Product item = itemRepository.findByIdAndDeleteFlag(itemForm.getId(), Constant.DELETED);

		if (item == null) {
			// 対象が無い場合、エラー
			return "redirect:/syserror";
		}

		// 削除フラグを戻す
		item.setDeleteFlag(Constant.NOT_DELETED);

		// 商品情報を保存
		itemRepository.save(item);

		// セッションの復活対象情報を削除
		session.removeAttribute("itemForm");

		// 復活完了画面　表示処理
		//二重送信対策のためリダイレクトを行う
		return "redirect:/admin/item/restore/complete";
	}

	/**
	 * 復活完了画面表示
	 *
	 * @return "admin/item/restore_complete"  復活完了画面
	 */
	@RequestMapping(path = "/admin/item/restore/complete", method = RequestMethod.GET)
	public String restoreCompleteRedirect() {

		return "admin/item/restore_complete";
	}

}
