package jp.co.sss.shop.controller.client.user;

import java.sql.Date;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import jp.co.sss.shop.bean.UserBean;
import jp.co.sss.shop.entity.User;
import jp.co.sss.shop.form.ClientUserUpdateForm;
import jp.co.sss.shop.repository.UserRepository;
import jp.co.sss.shop.util.Constant;

/**
 * 会員情報(マイページ)機能(一般会員用)のコントローラクラス
 *
 * @author SystemShared
 */
@Controller
public class ClientUserController {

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
	 * マイページ　表示処理
	 *
	 * @param model Viewとの値受渡し
	 * @return "client/user/detail" マイページ　表示
	 */
	@RequestMapping(path = "/client/user/detail", method = RequestMethod.GET)
	public String detail(Model model) {

		// セッションからログイン中の会員情報を取得
		UserBean sessionUserBean = (UserBean) session.getAttribute("user");
		if (sessionUserBean == null) {
			// ログインしていない場合、ログイン画面へリダイレクト
			return "redirect:/login";
		}
		User user = userRepository.findByIdAndDeleteFlag(sessionUserBean.getId(), Constant.NOT_DELETED);
		if (user == null) {
			// 該当する会員が存在しない場合、エラー
			return "redirect:/syserror";
		}

		// 表示する会員情報を生成
		UserBean userBean = new UserBean();
		userBean.setId(user.getId());
		userBean.setEmail(user.getEmail());
		userBean.setName(user.getName());
		userBean.setPhoneNumber(user.getPhoneNumber());
		userBean.setAuthority(user.getAuthority());

		// 会員情報をViewへ渡す
		model.addAttribute("userBean", userBean);

		return "client/user/detail";
	}

	/**
	 * マイページ　表示処理(POST)
	 * 変更・退会の各画面での「戻る」ボタン押下後の処理
	 *
	 * @return "redirect:/client/user/detail" マイページ　表示処理
	 */
	@RequestMapping(path = "/client/user/detail", method = RequestMethod.POST)
	public String detailBack() {

		// 入力途中のフォーム情報、エラー情報をセッションから削除
		session.removeAttribute("userForm");
		session.removeAttribute("result");

		return "redirect:/client/user/detail";
	}

	/**
	 * 変更入力画面　初期表示処理(POST)
	 * マイページの「変更」ボタン、または確認画面の「戻る」ボタン押下後の処理
	 *
	 * @return "redirect:/client/user/update/input" 変更入力画面　表示処理
	 */
	@RequestMapping(path = "/client/user/update/input", method = RequestMethod.POST)
	public String updateInput() {

		// セッションからログイン中の会員情報を取得
		UserBean sessionUserBean = (UserBean) session.getAttribute("user");
		if (sessionUserBean == null) {
			// ログインしていない場合、ログイン画面へリダイレクト
			return "redirect:/login";
		}

		// セッションスコープより入力情報を取り出す
		ClientUserUpdateForm userForm = (ClientUserUpdateForm) session.getAttribute("userForm");
		if (userForm == null) {
			// セッション情報がない場合、マイページからの遷移と判断し現在の会員情報から初期値を準備
			User user = userRepository.findByIdAndDeleteFlag(sessionUserBean.getId(), Constant.NOT_DELETED);
			if (user == null) {
				// 該当する会員が存在しない場合、エラー
				return "redirect:/syserror";
			}

			userForm = new ClientUserUpdateForm();
			BeanUtils.copyProperties(user, userForm);

			// 入力フォーム情報をセッションに保持
			session.setAttribute("userForm", userForm);
		}

		// 変更入力画面　表示処理
		return "redirect:/client/user/update/input";
	}

	/**
	 * 変更入力画面　表示処理(GET)
	 *
	 * @param model Viewとの値受渡し
	 * @return "client/user/update_input" 変更入力画面　表示
	 */
	@RequestMapping(path = "/client/user/update/input", method = RequestMethod.GET)
	public String updateInputShow(Model model) {

		ClientUserUpdateForm userForm = (ClientUserUpdateForm) session.getAttribute("userForm");
		if (userForm == null) {
			// セッション情報がない場合、エラー
			return "redirect:/syserror";
		}

		BindingResult result = (BindingResult) session.getAttribute("result");
		if (result != null) {
			// セッションにエラー情報がある場合、エラー情報をスコープに設定
			model.addAttribute("org.springframework.validation.BindingResult.userForm", result);
			// セッションからエラー情報を削除
			session.removeAttribute("result");
		}

		// 入力フォーム情報をスコープに設定
		model.addAttribute("userForm", userForm);

		return "client/user/update_input";
	}

	/**
	 * 変更確認　処理
	 *
	 * @param form 入力フォーム
	 * @param result 入力値チェックの結果
	 * @return
	 * 	入力値エラーあり："redirect:/client/user/update/input" 変更入力画面　表示処理
	 * 	入力値エラーなし："redirect:/client/user/update/check" 変更確認画面　表示処理
	 */
	@RequestMapping(path = "/client/user/update/check", method = RequestMethod.POST)
	public String updateCheck(@Valid @ModelAttribute("userForm") ClientUserUpdateForm form, BindingResult result) {

		// セッションからログイン中の会員情報を取得
		UserBean sessionUserBean = (UserBean) session.getAttribute("user");
		if (sessionUserBean == null) {
			// ログインしていない場合、ログイン画面へリダイレクト
			return "redirect:/login";
		}

		// 会員IDはクライアントからの入力を信用せず、サーバー側でログイン中の会員IDに固定する
		form.setId(sessionUserBean.getId());

		// 入力フォーム情報をセッションに保持
		session.setAttribute("userForm", form);

		if (result.hasErrors()) {
			// 入力値にエラーがあった場合、エラー情報をセッションに保持
			session.setAttribute("result", result);
			// 変更入力画面　表示処理
			return "redirect:/client/user/update/input";
		}

		// 変更確認画面　表示処理
		return "redirect:/client/user/update/check";
	}

	/**
	 * 変更確認画面　表示処理
	 *
	 * @param model Viewとの値受渡し
	 * @return "client/user/update_check" 変更確認画面　表示
	 */
	@RequestMapping(path = "/client/user/update/check", method = RequestMethod.GET)
	public String updateCheckShow(Model model) {

		ClientUserUpdateForm userForm = (ClientUserUpdateForm) session.getAttribute("userForm");
		if (userForm == null) {
			// セッション情報がない場合、エラー
			return "redirect:/syserror";
		}

		// 入力フォーム情報をスコープへ設定
		model.addAttribute("userForm", userForm);

		return "client/user/update_check";
	}

	/**
	 * 会員情報変更処理
	 *
	 * @return "redirect:/client/user/update/complete" 変更完了画面　表示処理
	 */
	@RequestMapping(path = "/client/user/update/complete", method = RequestMethod.POST)
	public String updateComplete() {

		// セッションからログイン中の会員情報を取得
		UserBean sessionUserBean = (UserBean) session.getAttribute("user");
		if (sessionUserBean == null) {
			// ログインしていない場合、ログイン画面へリダイレクト
			return "redirect:/login";
		}

		// セッション保持情報から入力値再取得
		ClientUserUpdateForm userForm = (ClientUserUpdateForm) session.getAttribute("userForm");
		if (userForm == null) {
			// セッション情報がない場合、エラー
			return "redirect:/syserror";
		}

		// 変更対象情報を取得(変更対象は常にログイン中の本人の会員情報のみ)
		User user = userRepository.findByIdAndDeleteFlag(sessionUserBean.getId(), Constant.NOT_DELETED);
		if (user == null) {
			// 対象が無い場合、エラー
			return "redirect:/syserror";
		}

		String deleteFlag = user.getDeleteFlag();
		Date insertDate = user.getInsertDate();
		Integer authority = user.getAuthority();

		// 入力フォーム情報を変更用エンティティに設定
		BeanUtils.copyProperties(userForm, user);

		// 入力値以外の項目を設定(権限は改ざん防止のため、常にDB上の既存値を維持する)
		user.setDeleteFlag(deleteFlag);
		user.setInsertDate(insertDate);
		user.setAuthority(authority);

		// 情報を保存
		userRepository.save(user);

		// セッション保存中のログインユーザ情報を更新
		sessionUserBean.setEmail(user.getEmail());
		sessionUserBean.setName(user.getName());
		sessionUserBean.setPhoneNumber(user.getPhoneNumber());
		session.setAttribute("user", sessionUserBean);

		// セッションから入力情報削除
		session.removeAttribute("userForm");

		// 変更完了画面　表示処理
		// 二重送信防止のためリダイレクトを行う
		return "redirect:/client/user/update/complete";
	}

	/**
	 * 変更完了画面　表示処理
	 *
	 * @return "client/user/update_complete" 変更完了画面　表示
	 */
	@RequestMapping(path = "/client/user/update/complete", method = RequestMethod.GET)
	public String updateCompleteShow() {

		return "client/user/update_complete";
	}

	/**
	 * 退会確認処理
	 *
	 * @return "redirect:/client/user/delete/check" 退会確認画面　表示処理
	 */
	@RequestMapping(path = "/client/user/delete/check", method = RequestMethod.POST)
	public String deleteCheck() {

		// セッションからログイン中の会員情報を取得
		UserBean sessionUserBean = (UserBean) session.getAttribute("user");
		if (sessionUserBean == null) {
			// ログインしていない場合、ログイン画面へリダイレクト
			return "redirect:/login";
		}

		// 退会対象の会員情報を取得(対象は常にログイン中の本人の会員情報のみ)
		User user = userRepository.findByIdAndDeleteFlag(sessionUserBean.getId(), Constant.NOT_DELETED);
		if (user == null) {
			// 対象が無い場合、エラー
			return "redirect:/syserror";
		}

		// 取得情報から表示フォーム情報を生成
		ClientUserUpdateForm userForm = new ClientUserUpdateForm();
		BeanUtils.copyProperties(user, userForm);

		// 情報フォームをセッションに保持
		session.setAttribute("userForm", userForm);

		// 退会確認画面　表示処理
		return "redirect:/client/user/delete/check";
	}

	/**
	 * 確認画面　表示処理
	 *
	 * @param model Viewとの値受渡し
	 * @return "client/user/delete_check" 退会確認画面　表示
	 */
	@RequestMapping(path = "/client/user/delete/check", method = RequestMethod.GET)
	public String deleteCheckShow(Model model) {

		ClientUserUpdateForm userForm = (ClientUserUpdateForm) session.getAttribute("userForm");
		if (userForm == null) {
			// セッション情報がない場合、エラー
			return "redirect:/syserror";
		}

		// 入力フォーム情報をスコープへ設定
		model.addAttribute("userForm", userForm);

		return "client/user/delete_check";
	}

	/**
	 * 退会(論理削除)処理
	 *
	 * @return "redirect:/client/user/delete/complete" 退会完了画面　表示処理
	 */
	@RequestMapping(path = "/client/user/delete/complete", method = RequestMethod.POST)
	public String deleteComplete() {

		// セッションからログイン中の会員情報を取得
		UserBean sessionUserBean = (UserBean) session.getAttribute("user");
		if (sessionUserBean == null) {
			// ログインしていない場合、ログイン画面へリダイレクト
			return "redirect:/login";
		}

		// セッションに退会確認情報が保持されているか確認
		ClientUserUpdateForm userForm = (ClientUserUpdateForm) session.getAttribute("userForm");
		if (userForm == null) {
			// セッション情報がない場合、エラー
			return "redirect:/syserror";
		}

		// 退会対象の会員情報を取得(対象は常にログイン中の本人の会員情報のみ)
		User user = userRepository.findByIdAndDeleteFlag(sessionUserBean.getId(), Constant.NOT_DELETED);
		if (user == null) {
			// 対象が無い場合、エラー
			return "redirect:/syserror";
		}

		// 削除フラグを立てる(論理削除)
		user.setDeleteFlag(Constant.DELETED);

		// 会員情報を保存
		userRepository.save(user);

		// 退会に伴いログアウトさせるため、セッション情報を破棄する
		session.invalidate();

		// 退会完了画面　表示処理
		return "redirect:/client/user/delete/complete";
	}

	/**
	 * 退会完了画面　表示処理
	 *
	 * @return "client/user/delete_complete" 退会完了画面　表示
	 */
	@RequestMapping(path = "/client/user/delete/complete", method = RequestMethod.GET)
	public String deleteCompleteShow() {

		return "client/user/delete_complete";
	}

}
