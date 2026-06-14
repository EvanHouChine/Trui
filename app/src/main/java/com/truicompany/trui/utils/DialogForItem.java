package com.truicompany.trui.utils;

import android.app.Dialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.truicompany.trui.R;

import java.util.ArrayList;
import java.util.List;

public class DialogForItem extends Dialog {
    private ListView dialog_list;
    private Context mcontext;
    private OnChoose onChoose;
    private ArrayList<String> lists;

    public DialogForItem(Context context) {
        super(context, R.style.ActionSheetDialogStyle);

        this.mcontext = context;

        setContentView(R.layout.bksetb03);
        getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        WindowManager.LayoutParams attributes = getWindow().getAttributes();
        attributes.alpha=1f;
        getWindow().setAttributes(attributes);
        setCancelable(true);
        lists = new ArrayList<>();
        dialog_list = (ListView) findViewById(R.id.dialog_list);
        dialog_list.setOnItemClickListener((parent, view, position, id) -> {
            if (onChoose != null) {
                onChoose.onOk(lists.get(position));
            }
            dismiss();
        });
    }

    public void setData(ArrayList<String> list) {
        this.lists = list;
        dialog_list.setAdapter(new OptionAdapter(mcontext, list));
    }

    /**
     * 列表选项适配器，优化 convertView 复用。
     */
    private static class OptionAdapter extends BaseAdapter {
        private final List<String> mList;
        private final LayoutInflater inflater;

        OptionAdapter(Context context, List<String> list) {
            this.mList = list;
            this.inflater = LayoutInflater.from(context);
        }

        @Override
        public int getCount() { return mList.size(); }

        @Override
        public String getItem(int position) { return mList.get(position); }

        @Override
        public long getItemId(int position) { return position; }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            if (convertView == null) {
                convertView = inflater.inflate(R.layout.listitems, parent, false);
            }
            ((TextView) convertView.findViewById(R.id.items)).setText(getItem(position));
            return convertView;
        }
    }

    public interface OnChoose {
        void onOk(String sysShare);
    }

    public void setListener(OnChoose listener) {
        this.onChoose = listener;
    }


}
