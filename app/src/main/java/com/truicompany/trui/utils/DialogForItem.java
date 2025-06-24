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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
        dialog_list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String ss = lists.get(position);
                if(onChoose != null) {
                    onChoose.onOk(ss);
                }
                dismiss();
            }
        });
    }

    public void setData(ArrayList<String> list) {
        this.lists = list;
        dialog_list.setAdapter(new xklAdar(mcontext, list));
    }


    private class xklAdar extends BaseAdapter {
        private List<String> mList;
        private Context mContext;

        public xklAdar(Context pContext, List<String> pList) {
            this.mContext = pContext;
            this.mList = pList;
        }
        @Override
        public int getCount() {
            return mList.size();
        }

        @Override
        public String getItem(int position) {
            return mList.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            View view = LayoutInflater.from(mContext).inflate(R.layout.listitems,parent,false);
            String sysShare =  getItem(position);
            TextView t1 = view.findViewById(R.id.items);
            t1.setText(sysShare);
            return view;
        }
    }




    public interface OnChoose {
        void onOk(String sysShare);
    }

    public void setListener(OnChoose listener) {
        this.onChoose = listener;
    }


    @Override
    public void dismiss() {
        super.dismiss();
    }


}
