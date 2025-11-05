package com.example.lab25

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.example.lab25.databinding.FragmentDialogBinding


class BookItemDialogFragment : DialogFragment() {

    private val binding by lazy {
        FragmentDialogBinding.inflate(layoutInflater)
    }

    interface OnDialogClickListener {
        fun onItemAdd(title: String, author: String, isRead: Boolean)
        fun onItemEdit(book: BookListItem.Book)
    }

    private lateinit var listener: OnDialogClickListener

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val type = arguments?.getInt(KEY_DIALOG_TYPE) ?: throw RuntimeException()

        val builder = if (type == DIALOG_ADD_ITEM) {
            AlertDialog.Builder(this.requireContext())
                .setView(binding.root)
                .setPositiveButton(getString(R.string.pos_button_add)) { dialog, which ->
//                    if (!checkFields()) {
//                        return@setPositiveButton
//                    }
                    listener.onItemAdd(
                        binding.etBookTitle.getString(),
                        binding.etBookAuthor.getString(),
                        binding.cbIsRead.isChecked
                    )
                    dialog.cancel()
                }
        } else {
            val editedBookItem = arguments?.getParcelable(KEY_EXTRA_ITEM, BookListItem.Book::class.java)
                ?: throw RuntimeException()
            binding.etBookTitle.setText(editedBookItem.title)
            binding.etBookAuthor.setText(editedBookItem.author)
            binding.cbIsRead.isChecked = editedBookItem.isRead

            AlertDialog.Builder(this.requireContext())
                .setView(binding.root)
                .setPositiveButton(getString(R.string.pos_button_change)) { dialog, which ->
//                    if (!checkFields()) {
//                        return@setPositiveButton
//                    }
                    listener.onItemEdit(
                        editedBookItem.copy(
                            title = binding.etBookTitle.getString(),
                            author = binding.etBookAuthor.getString(),
                            isRead = binding.cbIsRead.isChecked
                        )
                    )
                    dialog.cancel()
                }
        }
        return builder.create()
    }

//    private fun checkFields(): Boolean {
//        with(binding) {
//            if (etItemName.text.toString().isEmpty() || etItemCount.text.toString().isEmpty()) {
//                Toast.makeText(
//                    requireActivity(),
//                    getString(R.string.empty_fields_toast), Toast.LENGTH_SHORT
//                )
//                    .show()
//                return false
//            } else {
//                return true
//            }
//        }
//    }

    private fun EditText.getString(): String {
        return this.text.toString()
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        listener = context as OnDialogClickListener
    }

    companion object {
        fun addDialogFragment(): BookItemDialogFragment {
            val dialog = BookItemDialogFragment()
            val args = Bundle().apply {
                putInt(KEY_DIALOG_TYPE, DIALOG_ADD_ITEM)
            }
            dialog.arguments = args
            return dialog
        }

        fun editDialogFragment(book: BookListItem.Book): BookItemDialogFragment {
            val dialog = BookItemDialogFragment()
            val args = Bundle().apply {
                putInt(KEY_DIALOG_TYPE, DIALOG_EDIT_ITEM)
                putParcelable(KEY_EXTRA_ITEM, book)
            }
            dialog.arguments = args
            return dialog
        }

        private const val KEY_DIALOG_TYPE = "dialog_type"
        private const val KEY_EXTRA_ITEM = "shop_item"
        private const val DIALOG_ADD_ITEM = 0
        private const val DIALOG_EDIT_ITEM = 1
    }
}